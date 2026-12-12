package br.unitins.tp1.repository;

import java.util.List;
import java.util.Optional;

import br.unitins.tp1.model.Endereco;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EnderecoRepository implements PanacheRepository<Endereco> {

    public List<Endereco> findByPessoa(Long pessoaId) {
        return list("pessoa.id = ?1 order by id", pessoaId);
    }

    // Só encontra o endereço se ele for da pessoa informada (um cliente nunca vê o endereço de outro)
    public Optional<Endereco> findByIdAndPessoa(Long id, Long pessoaId) {
        return find("id = ?1 and pessoa.id = ?2", id, pessoaId).firstResultOptional();
    }
}
