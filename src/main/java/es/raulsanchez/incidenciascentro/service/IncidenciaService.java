package es.raulsanchez.incidenciascentro.service;

import es.raulsanchez.incidenciascentro.dto.*;
import es.raulsanchez.incidenciascentro.entity.*;
import es.raulsanchez.incidenciascentro.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.List;
@Service @RequiredArgsConstructor
public class IncidenciaService {
    private final IncidenciaRepository incidenciaRepository;
    private final UsuarioRepository usuarioRepository;

    private Usuario usuarioActual(Authentication auth) {
        return usuarioRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario inexistente"));
    }
    private boolean puedeVerTodas(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_TECNICO"));
    }
    private Incidencia buscar(Long id) {
        return incidenciaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidencia inexistente"));
    }
    private IncidenciaResponse respuesta(Incidencia i) {
        return new IncidenciaResponse(i.getId(), i.getTitulo(), i.getDescripcion(),
                i.getFechaCreacion(), i.getEstado(), i.getAutor().getId(), i.getAutor().getNombre());
    }
    public IncidenciaResponse crear(IncidenciaRequest request, Authentication auth) {
        Incidencia i = new Incidencia();
        i.setTitulo(request.titulo());
        i.setDescripcion(request.descripcion());
        i.setEstado(Estado.ABIERTA);
        i.setAutor(usuarioActual(auth)); // identidad autenticada, nunca el JSON
        return respuesta(incidenciaRepository.save(i));
    }
    public List<IncidenciaResponse> listar(Authentication auth) {
        Usuario usuario = usuarioActual(auth);
        List<Incidencia> incidencias;
        if (puedeVerTodas(auth)) incidencias = incidenciaRepository.findAll();
        else incidencias = incidenciaRepository.findByAutorId(usuario.getId());
        List<IncidenciaResponse> resultado = new ArrayList<>();
        for (Incidencia i : incidencias) resultado.add(respuesta(i));
        return resultado;
    }
    public IncidenciaResponse obtener(Long id, Authentication auth) {
        Usuario usuario = usuarioActual(auth);
        Incidencia i = buscar(id);
        // Comprobación de propiedad: protege también el acceso directo por URL.
        if (!puedeVerTodas(auth) && !i.getAutor().getId().equals(usuario.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La incidencia no es tuya");
        return respuesta(i);
    }
    public IncidenciaResponse cambiarEstado(Long id, Estado estado) {
        Incidencia i = buscar(id);
        i.setEstado(estado);
        return respuesta(incidenciaRepository.save(i));
    }
    public void borrar(Long id) { incidenciaRepository.delete(buscar(id)); }
}
