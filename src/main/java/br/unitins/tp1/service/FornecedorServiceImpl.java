package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.repository.FornecedorRepository;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped 
public class FornecedorServiceImpl implements FornecedorService {
    
    @Inject
    FornecedorRepository fornecedorRepository;
    @Inject 
    MesaRepository mesaRepository;

    @Override
    @Transactional
    public Fornecedor create(Fornecedor fornecedor) {
        // Relacionamento 1:1: uma marca só pode pertencer a um fornecedor
        if (fornecedorRepository.count("marca.id", fornecedor.getMarca().getId()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Marca já vinculada a outro fornecedor");
        }
        if (fornecedorRepository.count("cnpj", fornecedor.getCnpj()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Já existe um fornecedor com este CNPJ");
        }
        fornecedorRepository.persist(fornecedor);
        return fornecedor;
    }

    @Override
    @Transactional
    public void update(Long id, Fornecedor fornecedor) {
        Fornecedor persisted = findById(id);

        // Ignora o próprio fornecedor na contagem, para poder manter a mesma marca e o mesmo CNPJ
        if (fornecedorRepository.count("marca.id = ?1 and id <> ?2", fornecedor.getMarca().getId(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Marca já vinculada a outro fornecedor");
        }
        if (fornecedorRepository.count("cnpj = ?1 and id <> ?2", fornecedor.getCnpj(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Já existe um fornecedor com este CNPJ");
        }
 
        persisted.setNome(fornecedor.getNome());
        persisted.setTelefone(fornecedor.getTelefone());
        persisted.setEmail(fornecedor.getEmail());
        persisted.setCnpj(fornecedor.getCnpj());
        persisted.setMarca(fornecedor.getMarca());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (mesaRepository.count("fornecedor.id", id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Fornecedor possui mesas vinculadas");
        }
        if (!fornecedorRepository.deleteById(id)) {
            throw new NotFoundException("Fornecedor não encontrado");
        }
    }
 
    @Override
    public Fornecedor findById(Long id) {
        Fornecedor fornecedor = fornecedorRepository.findById(id);
        if (fornecedor == null) {
            throw new NotFoundException("Fornecedor não encontrado");
        }
        return fornecedor;
    }
 
    @Override
    public List<Fornecedor> findAll() {
        return fornecedorRepository.listAll();
    }
}
