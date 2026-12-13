package cl.lemac.autoregistro.api;

import cl.lemac.autoregistro.model.CatalogoAmbito;
import cl.lemac.autoregistro.repo.CatalogoAmbitoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class CatalogoController {

    private final CatalogoAmbitoRepository repo;

    public CatalogoController(CatalogoAmbitoRepository repo) {
        this.repo = repo;
    }

    public record CatalogoAmbitoDto(String ambito, List<String> opciones, List<String> acciones) {}
    public record CatalogosResponse(String version, List<CatalogoAmbitoDto> catalogos) {}

    @GetMapping({"/api/catalogos", "/catalogos"})
    public CatalogosResponse obtenerCatalogos() {
        List<CatalogoAmbitoDto> lista = repo.findAll().stream()
                .map(c -> new CatalogoAmbitoDto(c.ambito, c.opciones, c.acciones))
                .toList();
        return new CatalogosResponse("2026.12", lista);
    }

    @PutMapping("/api/admin/catalogos/{ambito}")
    public ResponseEntity<CatalogoAmbitoDto> actualizarAmbito(
            @PathVariable String ambito,
            @RequestBody CatalogoAmbitoDto dto) {
        CatalogoAmbito c = new CatalogoAmbito();
        c.ambito = ambito.toUpperCase();
        c.opciones = dto.opciones() != null ? dto.opciones() : List.of();
        c.acciones = dto.acciones() != null ? dto.acciones() : List.of();
        repo.save(c);
        return ResponseEntity.ok(new CatalogoAmbitoDto(c.ambito, c.opciones, c.acciones));
    }
}
