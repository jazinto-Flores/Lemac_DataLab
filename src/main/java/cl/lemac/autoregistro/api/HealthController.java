package cl.lemac.autoregistro.api;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    @GetMapping
    public Map<String, String> health() {
        return Map.of(
            "estado", "OK",
            "servicio", "AutoRegistro API - Lemac DataLab",
            "aviso", "Herramienta de apoyo y seguimiento personal. No diagnostica ni atiende urgencias clínicas."
        );
    }
}
