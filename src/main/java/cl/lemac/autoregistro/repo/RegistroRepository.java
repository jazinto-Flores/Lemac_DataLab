package cl.lemac.autoregistro.repo;

import cl.lemac.autoregistro.model.Registro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistroRepository extends JpaRepository<Registro, String> {
    List<Registro> findByUsuarioIdAndEliminadoFalseOrderByFechaDiaDescModificadoUtcDesc(Long usuarioId);
    List<Registro> findByUsuarioIdAndAmbitoAndEliminadoFalseOrderByFechaDiaDesc(Long usuarioId, String ambito);
}
