package es.raulsanchez.incidenciascentro.controller;

import es.raulsanchez.incidenciascentro.dto.*;
import es.raulsanchez.incidenciascentro.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/usuarios") @RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {
    private final UsuarioService usuarioService;
    @GetMapping
    public List<UsuarioResponse> listar() { return usuarioService.listar(); }
    @PatchMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @Valid @RequestBody RolRequest request) {
        return usuarioService.cambiarRol(id, request.rol());
    }
}
