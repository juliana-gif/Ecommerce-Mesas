package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Endereco;

// Todas as operações recebem o id da pessoa dona do token: o cliente só mexe nos próprios endereços
public interface EnderecoService {
    List<Endereco> findByPessoa(Long pessoaId);
    Endereco findById(Long id, Long pessoaId);
    Endereco create(Endereco endereco);
    void update(Long id, Long pessoaId, Endereco endereco);
    void delete(Long id, Long pessoaId);
}
