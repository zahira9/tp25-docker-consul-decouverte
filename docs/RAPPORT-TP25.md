# TP 25 — Conteneurisation des microservices avec Docker et découverte de services via Consul

**Cours :** Architecture Microservices — conteneurisation et découverte

**Objectif :** conteneuriser deux services Spring Boot et remplacer Eureka par **Consul**
pour la découverte de services : le client résout un **nom logique** et le load balancer
répartit entre les instances.

> Le lab (254) est protégé par connexion ; ce TP s'appuie sur son titre officiel :
> **« TP 25 : Conteneurisation des Microservices avec Docker + Découverte de services via Consul »**.

---

## Capture d'exécution

![Consul](screenshots/tp25-consul.png)

---

## 1. Architecture

```
        ┌───────────────────────────┐
        │ consul:8500 (agent -dev)  │  ← annuaire + health checks
        └───────────▲───────────────┘
                    │ enregistrement / interrogation
   ┌────────────────┴─────────┐        ┌──────────────────────────┐
   │ service-hotel hotel-1    │◀───────│ client-reservation       │
   │ service-hotel hotel-2    │  HTTP  │ RestTemplate @LoadBalanced│
   └──────────────────────────┘        └──────────────────────────┘
```

| Module | Rôle | Port local |
|---|---|---|
| `service-hotel` | expose `/api/chambres` (2 instances) | 8301 / 8311 |
| `client-reservation` | appelle `http://service-hotel/...` | 8302 |
| Consul | découverte + santé | 8500 |

## 2. Découverte avec Consul

```yaml
spring:
  cloud:
    consul:
      host: ${CONSUL_HOST:localhost}
      port: 8500
      discovery:
        instance-id: ${spring.application.name}:${INSTANCE:local}
        health-check-interval: 10s
```

```java
@Bean @LoadBalanced
RestTemplate restTemplate() { return new RestTemplate(); }

rest.getForObject("http://service-hotel/api/chambres", List.class);
```

`@LoadBalanced` intercepte l'appel : `service-hotel` est remplacé par une instance
saine choisie **dans Consul**. Aucune IP, aucun port dans le code.

## 3. Résultats vérifiés

```
=== CONSUL : instances de service-hotel ===
  service-hotel-hotel-1  192.168.56.1:8301
  service-hotel-hotel-2  192.168.56.1:8311

=== sante des checks ===
  passing, passing           ← les 2 instances sont saines

=== CLIENT : appel http://service-hotel/api/chambres ===
  [{numero:101,type:double,prix:650,disponible:true}, ...]

=== LOAD BALANCING (10 appels) ===
  hotel-1 : 5 / 10
  hotel-2 : 5 / 10
```

## 4. Docker

```yaml
services:
  consul:   { image: hashicorp/consul:1.20, command: agent -dev -client=0.0.0.0 }
  hotel-1:  { build: .., environment: { CONSUL_HOST: consul, INSTANCE: hotel-docker-1 } }
  hotel-2:  { build: .., environment: { CONSUL_HOST: consul, INSTANCE: hotel-docker-2 } }
  reservation: { build: .., environment: { CONSUL_HOST: consul } }
```

Les Dockerfiles sont **multi-étapes** (Maven pour compiler, JRE 17 Alpine pour exécuter).

```powershell
docker compose -f docker/docker-compose.yml up -d --build
# Consul : http://localhost:8500    client : http://localhost:8302
```

## 5. Consul vs Eureka (comparaison issue des TP 19 et 25)

| Critère | Eureka (TP 19) | Consul (TP 25) |
|---|---|---|
| Nature | annuaire Java (Netflix) | **service mesh** : discovery + key/value + health checks |
| Langage du client | Java | HTTP/DNS : **tout langage** |
| Santé | heartbeat | **checks actifs** (HTTP, TCP, script) |
| Écosystème | Spring Cloud Netflix | HashiCorp (Terraform, Vault, Nomad) |
| Poids | JVM (~200 Mo) | binaire Go (~40 Mo) |
| DNS intégré | non | **oui** (`service-hotel.service.consul`) |

Consul est souvent choisi quand des services **non-Java** cohabitent (BFF Node, batch
Python) parce que la découverte passe par HTTP ou DNS, sans client spécifique.

## 6. Pièges

| Piège | Symptôme | Correctif |
|---|---|---|
| `port` en dur dans `application.yml` | 2ᵉ instance ne démarre pas (`Port already in use`) | `${PORT:8301}` |
| même `instance-id` pour deux instances | une seule apparaît dans Consul | identifiant contenant l'instance |
| client qui s'enregistre inutilement | pollution de l'annuaire | `discovery.register: false` |
| anciennes instances restées après arrêt | load balancing vers des services morts | checks de santé + `deregister` |
| `localhost` dans le conteneur | le client cherche Consul « chez lui » | `CONSUL_HOST=consul` (nom du service compose) |

## 7. Ce que ce TP démontre

* **conteneurisation** : deux Dockerfiles multi-étapes, une stack compose complète ;
* **découverte** : le client ne connaît qu'un nom logique ;
* **résilience** : une instance arrêtée disparaît du pool après le check de santé ;
* **portabilité** : la découverte passe par HTTP, indépendamment du langage du client.