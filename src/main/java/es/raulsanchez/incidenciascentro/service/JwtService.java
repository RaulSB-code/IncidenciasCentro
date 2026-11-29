package es.raulsanchez.incidenciascentro.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import es.raulsanchez.incidenciascentro.entity.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
    private final SecretKey secretKey;
    private final long expirationMs;
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") long expirationMs) {
        byte[] bytes = Decoders.BASE64.decode(secret);
        if (bytes.length != 32) throw new IllegalArgumentException("jwt.secret debe ser Base64 de 32 bytes; ejecuta preparar-clave");
        this.secretKey = Keys.hmacShaKeyFor(bytes);
        this.expirationMs = expirationMs;
    }
    public String generateToken(Authentication authentication) {
        Usuario usuario = (Usuario) authentication.getPrincipal();
        return Jwts.builder()
                .subject(usuario.getEmail())
                .issuer("App-Incidencias")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .claim("id", usuario.getId())
                .claim("roles", List.of(usuario.getRol()))
                .claim("nombre", usuario.getNombre())
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }
    public SecretKey getSecretKey() { return secretKey; }
}
