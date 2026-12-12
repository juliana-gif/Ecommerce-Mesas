package br.unitins.tp1.repository;

import java.util.Optional;

import br.unitins.tp1.model.RecuperacaoSenha;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RecuperacaoSenhaRepository implements PanacheRepository<RecuperacaoSenha> {

    public Optional<RecuperacaoSenha> findByTokenHash(String tokenHash) {
        return find("tokenHash", tokenHash).firstResultOptional();
    }

    // Um pedido novo invalida os anteriores ainda abertos do mesmo usuário
    public void invalidarAbertos(Long usuarioId) {
        update("usado = true where usuario.id = ?1 and usado = false", usuarioId);
    }
}
