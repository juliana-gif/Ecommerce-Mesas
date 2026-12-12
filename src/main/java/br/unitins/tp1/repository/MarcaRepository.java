package br.unitins.tp1.repository;

import br.unitins.tp1.model.Marca;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped 
public class MarcaRepository implements PanacheRepository<Marca> {
    public Marca findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").firstResult();
    }
    public Marca findByPaisOrigem(String paisOrigem) {
        return find("upper(paisOrigem) LIKE upper(?1)", "%" + paisOrigem + "%").firstResult();
    }
}
