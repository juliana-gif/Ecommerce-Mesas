package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Material;
import br.unitins.tp1.repository.MaterialRepository;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class MaterialServiceImpl implements MaterialService {

    @Inject
    MaterialRepository materialRepository;
    @Inject 
    MesaRepository mesaRepository;

    @Override
    @Transactional
    public Material create(Material material) {
        if (materialRepository.count("upper(nome) = upper(?1)", material.getNome()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe um material com este nome");
        }
        materialRepository.persist(material);
        return material;
    }

    @Override
    @Transactional
    public void update(Long id, Material material) {
        Material persisted = findById(id);
        if (materialRepository.count("upper(nome) = upper(?1) and id <> ?2", material.getNome(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe um material com este nome");
        }
        persisted.setNome(material.getNome());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (mesaRepository.countByMaterial(id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Material possui mesas vinculadas");
        }
        if (!materialRepository.deleteById(id)) {
            throw new NotFoundException("Material não encontrado");
        }
    }

    @Override
    public Material findById(Long id) {
        Material material = materialRepository.findById(id);
        if (material == null) {
            throw new NotFoundException("Material não encontrado");
        }
        return material;
    }

    @Override
    public List<Material> findAll() {
        return materialRepository.listAll();
    }
}