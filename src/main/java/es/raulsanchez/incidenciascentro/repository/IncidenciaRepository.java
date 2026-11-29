package es.raulsanchez.incidenciascentro.repository;

import es.raulsanchez.incidenciascentro.entity.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    List<Incidencia> findByAutorId(Long autorId);
}
