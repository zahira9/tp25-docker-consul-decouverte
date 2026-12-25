package ma.uca.mlia.servicehotel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/** S'enregistre dans Consul au demarrage (spring.cloud.consul.discovery). */
@SpringBootApplication
@EnableDiscoveryClient
public class HotelApplication {
    public static void main(String[] args) {
        SpringApplication.run(HotelApplication.class, args);
    }
}