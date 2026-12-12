package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.RecuperacaoSenha;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.RecuperacaoSenhaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.ws.rs.core.Response;

class RecuperacaoSenhaServiceTest {

    private RecuperacaoSenhaService service;
    private UsuarioRepository usuarioRepository;
    private RecuperacaoSenhaRepository recuperacaoRepository;
    private Mailer mailer;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        recuperacaoRepository = mock(RecuperacaoSenhaRepository.class);
        mailer = mock(Mailer.class);

        service = new RecuperacaoSenhaService();
        service.usuarioRepository = usuarioRepository;
        service.recuperacaoRepository = recuperacaoRepository;
        service.mailer = mailer;

        usuario = new Usuario();
        usuario.setId(2L);
        usuario.setLogin("maria@email.com");
        usuario.setSenha("hash-antigo");
    }

    // ---------- solicitar ----------

    @Test
    @DisplayName("solicitar: email cadastrado grava só o hash do token e envia o token por email")
    void solicitar_emailCadastrado_enviaEmail() {
        when(usuarioRepository.findByLogin("maria@email.com")).thenReturn(Optional.of(usuario));

        service.solicitar(" Maria@Email.com ");

        ArgumentCaptor<RecuperacaoSenha> recuperacao = ArgumentCaptor.forClass(RecuperacaoSenha.class);
        verify(recuperacaoRepository).invalidarAbertos(2L);
        verify(recuperacaoRepository).persist(recuperacao.capture());

        ArgumentCaptor<Mail> email = ArgumentCaptor.forClass(Mail.class);
        verify(mailer).send(email.capture());
        assertEquals("maria@email.com", email.getValue().getTo().get(0));

        // o token que foi no email bate com o hash salvo, mas o banco não guarda o token em si
        String corpo = email.getValue().getText();
        String token = corpo.substring(corpo.indexOf("Token: ") + 7, corpo.indexOf("\n", corpo.indexOf("Token: ")));
        assertEquals(RecuperacaoSenhaService.hash(token), recuperacao.getValue().getTokenHash());
        assertNotEquals(token, recuperacao.getValue().getTokenHash());
        assertTrue(recuperacao.getValue().getExpiraEm().isAfter(LocalDateTime.now().plusMinutes(29)));
    }

    @Test
    @DisplayName("solicitar: email não cadastrado não grava nada nem envia email (e não lança erro)")
    void solicitar_emailInexistente_naoFazNada() {
        when(usuarioRepository.findByLogin("ninguem@email.com")).thenReturn(Optional.empty());

        service.solicitar("ninguem@email.com");

        verify(recuperacaoRepository, never()).persist(any(RecuperacaoSenha.class));
        verify(mailer, never()).send(any(Mail[].class));
    }

    // ---------- redefinir ----------

    private RecuperacaoSenha recuperacao(String token, LocalDateTime expiraEm, boolean usado) {
        RecuperacaoSenha recuperacao = new RecuperacaoSenha();
        recuperacao.setUsuario(usuario);
        recuperacao.setTokenHash(RecuperacaoSenhaService.hash(token));
        recuperacao.setExpiraEm(expiraEm);
        recuperacao.setUsado(usado);
        return recuperacao;
    }

    @Test
    @DisplayName("redefinir: token válido troca a senha e marca o token como usado")
    void redefinir_tokenValido_trocaSenha() {
        RecuperacaoSenha recuperacao = recuperacao("tok", LocalDateTime.now().plusMinutes(10), false);
        when(recuperacaoRepository.findByTokenHash(RecuperacaoSenhaService.hash("tok")))
                .thenReturn(Optional.of(recuperacao));

        service.redefinir("tok", "nova123");

        assertTrue(Usuario.validarSenha("nova123", usuario.getSenha()));
        assertTrue(recuperacao.getUsado());
    }

    @Test
    @DisplayName("redefinir: token expirado lança 400 e mantém a senha")
    void redefinir_tokenExpirado_lanca400() {
        when(recuperacaoRepository.findByTokenHash(RecuperacaoSenhaService.hash("tok")))
                .thenReturn(Optional.of(recuperacao("tok", LocalDateTime.now().minusMinutes(1), false)));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.redefinir("tok", "nova123"));

        assertEquals(Response.Status.BAD_REQUEST, erro.getStatus());
        assertEquals("hash-antigo", usuario.getSenha());
    }

    @Test
    @DisplayName("redefinir: token já usado lança 400")
    void redefinir_tokenUsado_lanca400() {
        when(recuperacaoRepository.findByTokenHash(RecuperacaoSenhaService.hash("tok")))
                .thenReturn(Optional.of(recuperacao("tok", LocalDateTime.now().plusMinutes(10), true)));

        assertThrows(BusinessValidationException.class, () -> service.redefinir("tok", "nova123"));
        assertEquals("hash-antigo", usuario.getSenha());
    }

    @Test
    @DisplayName("redefinir: token inexistente lança 400")
    void redefinir_tokenInexistente_lanca400() {
        when(recuperacaoRepository.findByTokenHash(any())).thenReturn(Optional.empty());

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.redefinir("qualquer", "nova123"));
        assertEquals("Token inválido ou expirado", erro.getMessage());
    }

    @Test
    @DisplayName("gerarToken: cada chamada gera um token diferente")
    void gerarToken_aleatorio() {
        assertFalse(RecuperacaoSenhaService.gerarToken().equals(RecuperacaoSenhaService.gerarToken()));
    }
}
