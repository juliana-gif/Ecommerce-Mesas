package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.repository.FornecedorRepository;
import br.unitins.tp1.repository.MarcaRepository;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class MarcaServiceImpl implements MarcaService {

    @Inject
    MarcaRepository marcaRepository;
    @Inject 
    MesaRepository mesaRepository;
    @Inject 
    FornecedorRepository fornecedorRepository;

    @Override
    @Transactional
    public Marca create(Marca marca) {
        if (marcaRepository.count("upper(nome) = upper(?1)", marca.getNome()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe uma marca com este nome");
        }
        marcaRepository.persist(marca);
        return marca;
    }

    @Override
    @Transactional
    public void update(Long id, Marca marca) {
        Marca persisted = findById(id);
        if (marcaRepository.count("upper(nome) = upper(?1) and id <> ?2", marca.getNome(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe uma marca com este nome");
        }
        persisted.setNome(marca.getNome());
        persisted.setPaisOrigem(marca.getPaisOrigem());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (fornecedorRepository.count("marca.id", id) > 0 || mesaRepository.count("marca.id", id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Marca possui fornecedor ou mesas vinculados");
        }
        if (!marcaRepository.deleteById(id)) {
            throw new NotFoundException("Marca não encontrada");
        }
    }

    @Override
    public Marca findById(Long id) {
        Marca marca = marcaRepository.findById(id);
        if (marca == null) {
            throw new NotFoundException("Marca não encontrada");
        }
        return marca;
    }

    @Override
    public List<Marca> findAll() {
        return marcaRepository.listAll();
    }
}