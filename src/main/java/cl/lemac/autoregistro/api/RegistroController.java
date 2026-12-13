package cl.lemac.autoregistro.api;

import cl.lemac.autoregistro.model.Registro;
import cl.lemac.autoregistro.model.Usuario;
import cl.lemac.autoregistro.repo.RegistroRepository;
import cl.lemac.autoregistro.repo.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/registros")
public class RegistroController {

    private final RegistroRepository registroRepo;
    private final UsuarioRepository usuarioRepo;
    private static final Set<String> AMBITOS_VALIDOS = Set.of("ESTADO_ANIMO", "NEURODESARROLLO", "DBT", "ADICCIONES");

    public RegistroController(RegistroRepository registroRepo, UsuarioRepository usuarioRepo) {
        this.registroRepo = registroRepo;
        this.usuarioRepo = usuarioRepo;
    }

    public record RegistroDto(
            String id,
            String fechaDia,
            String ambito,
            int nivel,
            Integer nivelElevacion,
            Integer horasSueno,
            boolean riesgoAlto,
            boolean psicosis,
            String opcion,
            String accion,
            String estadoObjetivo,
            String notas,
            long modificadoUtc,
            boolean eliminado,
            boolean editado
    ) {}

    public record AvisoApoyo(boolean requiereApoyo, String mensaje, List<String> lineasAyuda) {}
    public record RegistroConAvisoResponse(RegistroDto registro, AvisoApoyo avisoApoyo) {}
    public record SyncResponse(int sincronizados, List<RegistroDto> registrosActualizados) {}

    private Usuario getUsuarioActual(Authentication auth) {
        return usuarioRepo.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new SecurityException("Usuario no encontrado"));
    }

    private RegistroDto toDto(Registro r) {
        return new RegistroDto(
                r.id, r.fechaDia, r.ambito, r.nivel, r.nivelElevacion, r.horasSueno,
                r.riesgoAlto, r.psicosis, r.opcion, r.accion, r.estadoObjetivo,
                r.notas, r.modificadoUtc, r.eliminado, r.editado
        );
    }

    private AvisoApoyo evaluarRiesgo(Registro r) {
        boolean critico = r.nivel >= 4 || (r.nivelElevacion != null && r.nivelElevacion >= 4) || r.riesgoAlto || r.psicosis;
        if (!critico) {
            return new AvisoApoyo(false, "Registro guardado correctamente.", List.of());
        }
        return new AvisoApoyo(
                true,
                "Detectamos un nivel crítico. Esta app no atiende urgencias; por favor contacta una línea de apoyo gratuita:",
                List.of("*4141 (Prevención del Suicidio)", "600 360 7777 (Salud Responde)", "131 (SAMU Urgencias)")
        );
    }

    @GetMapping
    public List<RegistroDto> listar(@RequestParam(required = false) String ambito, Authentication auth) {
        Usuario u = getUsuarioActual(auth);
        List<Registro> lista = (ambito != null && !ambito.isBlank())
                ? registroRepo.findByUsuarioIdAndAmbitoAndEliminadoFalseOrderByFechaDiaDesc(u.id, ambito.toUpperCase())
                : registroRepo.findByUsuarioIdAndEliminadoFalseOrderByFechaDiaDescModificadoUtcDesc(u.id);
        return lista.stream().map(this::toDto).toList();
    }

    @PostMapping
    public ResponseEntity<RegistroConAvisoResponse> guardar(@RequestBody RegistroDto req, Authentication auth) {
        validar(req);
        Usuario u = getUsuarioActual(auth);
        String ambitoUpper = req.ambito().toUpperCase();
        String idDeterminista = (req.id() != null && !req.id().isBlank())
                ? req.id()
                : u.email + "|" + req.fechaDia() + "|" + ambitoUpper;

        Optional<Registro> existente = registroRepo.findById(idDeterminista);
        Registro r = existente.orElseGet(Registro::new);
        boolean esEdicion = existente.isPresent() && !r.eliminado;

        r.id = idDeterminista;
        r.fechaDia = req.fechaDia();
        r.ambito = ambitoUpper;
        r.nivel = req.nivel();
        r.nivelElevacion = req.nivelElevacion();
        r.horasSueno = req.horasSueno();
        r.riesgoAlto = req.riesgoAlto();
        r.psicosis = req.psicosis();
        r.opcion = req.opcion() != null ? req.opcion() : "";
        r.accion = req.accion() != null ? req.accion() : "";
        r.estadoObjetivo = req.estadoObjetivo();
        r.notas = req.notas() != null ? req.notas() : "";
        r.modificadoUtc = req.modificadoUtc() > 0 ? req.modificadoUtc() : System.currentTimeMillis();
        r.eliminado = req.eliminado();
        r.editado = esEdicion || req.editado();
        r.usuario = u;

        Registro guardado = registroRepo.save(r);
        return ResponseEntity.status(esEdicion ? 200 : 201)
                .body(new RegistroConAvisoResponse(toDto(guardado), evaluarRiesgo(guardado)));
    }

    @PostMapping("/sync")
    public SyncResponse sincronizarLote(@RequestBody List<RegistroDto> pendientes, Authentication auth) {
        Usuario u = getUsuarioActual(auth);
        int procesados = 0;

        for (RegistroDto dto : pendientes) {
            validar(dto);
            String ambitoUpper = dto.ambito().toUpperCase();
            String id = (dto.id() != null && !dto.id().isBlank())
                    ? dto.id()
                    : u.email + "|" + dto.fechaDia() + "|" + ambitoUpper;

            Optional<Registro> opt = registroRepo.findById(id);
            if (opt.isPresent() && opt.get().modificadoUtc >= dto.modificadoUtc()) {
                continue;
            }

            Registro r = opt.orElseGet(Registro::new);
            boolean esEdicion = opt.isPresent();

            r.id = id;
            r.fechaDia = dto.fechaDia();
            r.ambito = ambitoUpper;
            r.nivel = dto.nivel();
            r.nivelElevacion = dto.nivelElevacion();
            r.horasSueno = dto.horasSueno();
            r.riesgoAlto = dto.riesgoAlto();
            r.psicosis = dto.psicosis();
            r.opcion = dto.opcion() != null ? dto.opcion() : "";
            r.accion = dto.accion() != null ? dto.accion() : "";
            r.estadoObjetivo = dto.estadoObjetivo();
            r.notas = dto.notas() != null ? dto.notas() : "";
            r.modificadoUtc = dto.modificadoUtc() > 0 ? dto.modificadoUtc() : System.currentTimeMillis();
            r.eliminado = dto.eliminado();
            r.editado = esEdicion || dto.editado();
            r.usuario = u;

            registroRepo.save(r);
            procesados++;
        }

        List<RegistroDto> todos = registroRepo
                .findByUsuarioIdAndEliminadoFalseOrderByFechaDiaDescModificadoUtcDesc(u.id)
                .stream().map(this::toDto).toList();

        return new SyncResponse(procesados, todos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarLogico(@PathVariable String id, Authentication auth) {
        Usuario u = getUsuarioActual(auth);
        Registro r = registroRepo.findById(id).orElseThrow(NoSuchElementException::new);
        if (!r.usuario.id.equals(u.id)) {
            throw new SecurityException("No tienes permiso para eliminar este registro");
        }
        r.eliminado = true;
        r.modificadoUtc = System.currentTimeMillis();
        registroRepo.save(r);
        return ResponseEntity.noContent().build();
    }

    private void validar(RegistroDto req) {
        if (req.ambito() == null || !AMBITOS_VALIDOS.contains(req.ambito().toUpperCase())) {
            throw new IllegalArgumentException("Ámbito inválido. Valores permitidos: " + AMBITOS_VALIDOS);
        }
        if (req.fechaDia() == null || !req.fechaDia().matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            throw new IllegalArgumentException("fechaDia debe tener formato yyyy-MM-dd");
        }
        if (req.nivel() < 0 || req.nivel() > 4) {
            throw new IllegalArgumentException("La escala común de nivel debe estar entre 0 y 4");
        }
        if (req.nivelElevacion() != null && (req.nivelElevacion() < 0 || req.nivelElevacion() > 4)) {
            throw new IllegalArgumentException("nivelElevacion debe estar entre 0 y 4");
        }
    }
}
