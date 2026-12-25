# TP 25 — Docker + Consul : découverte de services

Deux services Spring Boot conteneurisés, découvrant et consommant un service par **nom
logique** via **Consul**, avec load balancing vérifié (5/5 sur deux instances).

📄 **Rapport : [docs/RAPPORT-TP25.md](docs/RAPPORT-TP25.md)**

## Aperçu

![Consul](docs/screenshots/tp25-consul.png)

## Lancer

```powershell
# version locale (sans Docker)
docker run -d --name tp25-consul -p 8500:8500 hashicorp/consul:1.20 agent -dev -client=0.0.0.0
mvn -q -DskipTests package
$env:INSTANCE="hotel-1"; $env:PORT="8301"; java -jar service-hotel/target/service-hotel.jar
$env:INSTANCE="hotel-2"; $env:PORT="8311"; java -jar service-hotel/target/service-hotel.jar
$env:PORT="8302"; java -jar client-reservation/target/client-reservation.jar

# ou en conteneurs
docker compose -f docker/docker-compose.yml up -d --build
```

- Consul : <http://localhost:8500>
- client : <http://localhost:8302/api/reservations/chambres>

## Points clés

- `spring-cloud-starter-consul-discovery` : enregistrement automatique + health checks
- `@LoadBalanced RestTemplate` + `http://service-hotel/...` : **aucune URL en dur**
- load balancing mesuré : **5 / 5** sur deux instances
- Dockerfile **multi-étapes** (Maven → JRE Alpine)
- `${PORT:8301}` indispensable pour lancer deux instances
- Consul parle HTTP/DNS : adapté aux clients **non-Java**