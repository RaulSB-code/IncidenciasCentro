package es.raulsanchez.incidenciascentro.controller;

import es.raulsanchez.incidenciascentro.dto.*;
import es.raulsanchez.incidenciascentro.service.IncidenciaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/incidencias") @RequiredArgsConstructor
public class IncidenciaController {
    private final IncidenciaService incidenciaService;
    @GetMapping
    public List<IncidenciaResponse> listar(Authentication auth) { return incidenciaService.listar(auth); }
    @GetMapping("/{id}")
    public IncidenciaResponse obtener(@PathVariable Long id, Authentication auth) {
        return incidenciaService.obtener(id, auth);
    }
    @PostMapping
    public ResponseEntity<IncidenciaResponse> crear(@Valid @RequestBody IncidenciaRequest request, Authentication auth) {
        return ResponseEntity.status(201).body(incidenciaService.crear(request, auth));
    }
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('TECNICO','ADMIN')")
    public IncidenciaResponse estado(@PathVariable Long id, @Valid @RequestBody EstadoRequest request) {
        return incidenciaService.cambiarEstado(id, request.estado());
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        incidenciaService.borrar(id);
        return ResponseEntity.noContent().build();
    }
}
