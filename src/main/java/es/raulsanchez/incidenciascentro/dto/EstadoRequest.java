package es.raulsanchez.incidenciascentro.dto;

import jakarta.validation.constraints.NotNull;
import es.raulsanchez.incidenciascentro.entity.Estado;
public record EstadoRequest(@NotNull Estado estado) {}
