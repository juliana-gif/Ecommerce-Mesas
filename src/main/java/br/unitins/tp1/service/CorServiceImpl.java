package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Cor;
import br.unitins.tp1.repository.CorRepository;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class CorServiceImpl implements CorService {

    @Inject
    CorRepository corRepository;
    @Inject 
    MesaRepository mesaRepository;

    @Override
    @Transactional
    public Cor create(Cor cor) {
        if (corRepository.count("upper(nome) = upper(?1)", cor.getNome()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe uma cor com este nome");
        }
        corRepository.persist(cor);
        return cor;
    }

    @Override
    @Transactional
    public void update(Long id, Cor cor) {
        Cor persisted = findById(id);
        if (corRepository.count("upper(nome) = upper(?1) and id <> ?2", cor.getNome(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe uma cor com este nome");
        }
        persisted.setNome(cor.getNome());
        persisted.setCodigoHexadecimal(cor.getCodigoHexadecimal());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (mesaRepository.count("cor.id", id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Cor possui mesas vinculadas");
        }
        if (!corRepository.deleteById(id)) {
            throw new NotFoundException("Cor não encontrada");
        }
    }

    @Override
    public Cor findById(Long id) {
        Cor cor = corRepository.findById(id);
        if (cor == null) {
            throw new NotFoundException("Cor não encontrada");
        }
        return cor;
    }

    @Override
    public List<Cor> findAll() {
        return corRepository.listAll();
    }
}