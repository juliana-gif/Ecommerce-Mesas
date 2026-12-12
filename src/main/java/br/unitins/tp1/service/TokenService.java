package br.unitins.tp1.service;

import java.time.Instant;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class TokenService {

    private static final long DURACAO_SEGUNDOS = 3600; // 1 hora

    @Inject
    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    public String gerarToken(Long usuarioId, String login, Set<String> perfis) {
        Instant agora = Instant.now();

        return Jwt.issuer(issuer)
                .upn(login)
                .subject(usuarioId.toString())
                .groups(perfis)
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(DURACAO_SEGUNDOS))
                .claim("userId", usuarioId)
                .sign();
    }
}
