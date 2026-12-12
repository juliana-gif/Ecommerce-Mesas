package br.unitins.tp1.repository;

import br.unitins.tp1.model.Cliente;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ClienteRepository implements PanacheRepository<Cliente> {

    public boolean existsByCpf(String cpf) {
        return count("cpf", cpf) > 0;
    }

    // Usado na edição de dados: o próprio cliente pode manter o CPF que já tem
    public boolean existsByCpfEmOutroCliente(String cpf, Long clienteId) {
        return count("cpf = ?1 and id <> ?2", cpf, clienteId) > 0;
    }
}
