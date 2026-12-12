package br.unitins.tp1.service;

import org.eclipse.microprofile.jwt.JsonWebToken;

import br.unitins.tp1.model.Usuario;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;

// Devolve o usuário dono do token da requisição atual. Usado pelos endpoints com JWT (/auth/me e as próximas etapas).
@RequestScoped
public class UsuarioAutenticadoService {

    @Inject
    JsonWebToken jwt;

    @Inject
    UsuarioService usuarioService;

    public Usuario obter() {
        if (jwt.getSubject() == null) {
            throw new NotAuthorizedException("Autenticação obrigatória", "Bearer");
        }

        final Long usuarioId;
        try {
            usuarioId = Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new NotAuthorizedException("Token inválido", "Bearer");
        }
        return usuarioService.obterUsuarioById(usuarioId);
    }
}
