package es.raulsanchez.incidenciascentro.service;

import es.raulsanchez.incidenciascentro.dto.UsuarioResponse;
import es.raulsanchez.incidenciascentro.entity.Usuario;
import es.raulsanchez.incidenciascentro.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;
@Service @RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private UsuarioResponse respuesta(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol());
    }
    public List<UsuarioResponse> listar() {
        List<UsuarioResponse> lista = new ArrayList<>();
        for (Usuario u : usuarioRepository.findAll()) lista.add(respuesta(u));
        return lista;
    }
    public UsuarioResponse cambiarRol(Long id, String rol) {
        if (!List.of("ROLE_USER", "ROLE_TECNICO", "ROLE_ADMIN").contains(rol))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol no admitido");
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario inexistente"));
        u.setRol(rol);
        return respuesta(usuarioRepository.save(u));
    }
}
