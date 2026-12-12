package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Fornecedor;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FornecedorRepository implements PanacheRepository<Fornecedor>{

     public List<Fornecedor> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list();
    }
     public List<Fornecedor> findByCnpj(String cnpj) {
        return find("upper(cnpj) LIKE upper(?1)", "%" + cnpj + "%").list();
    }
}
