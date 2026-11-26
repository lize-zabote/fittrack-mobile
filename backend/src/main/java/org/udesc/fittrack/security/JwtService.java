package org.udesc.fittrack.security;

import org.udesc.fittrack.regra.Datas;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.udesc.fittrack.domain.Usuario;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    public record TokenEmitido(String token, OffsetDateTime expiraEm) { }

    private final SecretKey chave;
    private final Duration validade;

    public JwtService(@Value("${fittrack.jwt.secret}") String segredo,
                      @Value("${fittrack.jwt.validade-horas}") long validadeHoras) {
        byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("FITTRACK_JWT_SECRET deve ter pelo menos 32 caracteres.");
        }
        this.chave = Keys.hmacShaKeyFor(bytes);
        this.validade = Duration.ofHours(validadeHoras);
    }

    public TokenEmitido emitir(Usuario usuario) {
        Instant agora = Instant.now();
        Instant expira = agora.plus(validade);
        String token = Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .issuedAt(Date.from(agora))
                .expiration(Date.from(expira))
                .signWith(chave)
                .compact();
        return new TokenEmitido(token, expira.atZone(Datas.FUSO).toOffsetDateTime());
    }

    public Optional<Integer> validar(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(chave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Optional.of(Integer.valueOf(claims.getSubject()));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
