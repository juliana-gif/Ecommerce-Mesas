package br.unitins.tp1.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.RecuperacaoSenha;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.RecuperacaoSenhaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

// "Esqueci minha senha": gera um token de uso único, válido por 30 minutos, e envia por email
@ApplicationScoped
public class RecuperacaoSenhaService {

    static final int VALIDADE_MINUTOS = 30;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    RecuperacaoSenhaRepository recuperacaoRepository;

    @Inject
    Mailer mailer;

    // Se o email não existir, não faz nada e não dá erro: assim ninguém descobre quais emails têm conta
    @Transactional
    public void solicitar(String email) {
        String login = email.trim().toLowerCase(Locale.ROOT);
        usuarioRepository.findByLogin(login).ifPresent(usuario -> {
            recuperacaoRepository.invalidarAbertos(usuario.getId());

            String token = gerarToken();
            RecuperacaoSenha recuperacao = new RecuperacaoSenha();
            recuperacao.setUsuario(usuario);
            recuperacao.setTokenHash(hash(token));
            recuperacao.setExpiraEm(LocalDateTime.now().plusMinutes(VALIDADE_MINUTOS));
            recuperacaoRepository.persist(recuperacao);

            mailer.send(Mail.withText(usuario.getLogin(),
                    "Recuperação de senha - Loja de Mesas",
                    "Recebemos um pedido para redefinir a sua senha.\n\n"
                            + "Token: " + token + "\n\n"
                            + "Envie esse token com a nova senha em POST /auth/redefinir-senha.\n"
                            + "Ele vale por " + VALIDADE_MINUTOS + " minutos e só pode ser usado uma vez.\n"
                            + "Se não foi você, ignore este email."));
        });
    }

    @Transactional
    public void redefinir(String token, String novaSenha) {
        RecuperacaoSenha recuperacao = recuperacaoRepository.findByTokenHash(hash(token))
                .filter(r -> r.isValido(LocalDateTime.now()))
                .orElseThrow(() -> new BusinessValidationException(Response.Status.BAD_REQUEST,
                        "Token inválido ou expirado"));

        Usuario usuario = recuperacao.getUsuario();
        usuario.setSenha(Usuario.gerarHash(novaSenha));
        recuperacao.setUsado(true);
    }

    static String gerarToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }
}
