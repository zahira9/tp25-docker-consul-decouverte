package ma.uca.mlia.clientreservation;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final RestTemplate rest;

    public ReservationController(RestTemplate rest) {
        this.rest = rest;
    }

    @GetMapping("/chambres")
    public List<?> chambres() {
        // nom logique du service : aucun port, aucune IP ici
        return rest.getForObject("http://service-hotel/api/chambres", List.class);
    }

    @GetMapping("/instance-hotel")
    public Map<?, ?> instanceHotel() {
        return rest.getForObject("http://service-hotel/api/chambres/instance", Map.class);
    }
}