package es.raulsanchez.incidenciascentro.dto;

import jakarta.validation.constraints.*;
public record RolRequest(@NotBlank @Pattern(regexp="ROLE_USER|ROLE_TECNICO|ROLE_ADMIN", message="Rol no admitido") String rol) {}
