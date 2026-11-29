package es.raulsanchez.incidenciascentro.dto;

import jakarta.validation.constraints.*;
public record IncidenciaRequest(@NotBlank @Size(max=150) String titulo, @NotBlank @Size(max=2000) String descripcion) {}
