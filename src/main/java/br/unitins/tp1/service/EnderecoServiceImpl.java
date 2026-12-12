package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.repository.EnderecoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class EnderecoServiceImpl implements EnderecoService {

    @Inject
    EnderecoRepository enderecoRepository;

    @Override
    public List<Endereco> findByPessoa(Long pessoaId) {
        return enderecoRepository.findByPessoa(pessoaId);
    }

    // Endereço de outro cliente responde 404, como se não existisse
    @Override
    public Endereco findById(Long id, Long pessoaId) {
        return enderecoRepository.findByIdAndPessoa(id, pessoaId)
                .orElseThrow(() -> new NotFoundException("Endereço não encontrado"));
    }

    @Override
    @Transactional
    public Endereco create(Endereco endereco) {
        enderecoRepository.persist(endereco);
        return endereco;
    }

    @Override
    @Transactional
    public void update(Long id, Long pessoaId, Endereco endereco) {
        Endereco enderecoBanco = findById(id, pessoaId);
        enderecoBanco.setLogradouro(endereco.getLogradouro());
        enderecoBanco.setNumero(endereco.getNumero());
        enderecoBanco.setComplemento(endereco.getComplemento());
        enderecoBanco.setBairro(endereco.getBairro());
        enderecoBanco.setCidade(endereco.getCidade());
        enderecoBanco.setEstado(endereco.getEstado());
        enderecoBanco.setCep(endereco.getCep());
    }

    @Override
    @Transactional
    public void delete(Long id, Long pessoaId) {
        enderecoRepository.delete(findById(id, pessoaId));
    }
}
