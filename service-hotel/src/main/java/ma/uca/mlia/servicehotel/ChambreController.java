package ma.uca.mlia.servicehotel;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chambres")
public class ChambreController {

    public record Chambre(int numero, String type, double prix, boolean disponible) { }

    private final String instance;

    public ChambreController(@Value("${INSTANCE:local}") String instance) {
        this.instance = instance;
    }

    @GetMapping
    public List<Chambre> disponibles() {
        return List.of(
                new Chambre(101, "double", 650, true),
                new Chambre(102, "suite", 1200, true),
                new Chambre(103, "simple", 400, false));
    }

    @GetMapping("/instance")
    public Map<String, String> instance() {
        return Map.of("service", "service-hotel", "instance", instance);
    }
}