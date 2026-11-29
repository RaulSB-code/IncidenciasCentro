package es.raulsanchez.incidenciascentro.dto;

import java.time.LocalDateTime;
import es.raulsanchez.incidenciascentro.entity.Estado;
public record IncidenciaResponse(Long id, String titulo, String descripcion, LocalDateTime fechaCreacion, Estado estado, Long autorId, String autorNombre) {}
