package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class MesaServiceImpl implements MesaService {

    @Inject
    MesaRepository mesaRepository;

    @Override
    @Transactional
    public Mesa create(Mesa mesa) {
        if (mesaRepository.count("upper(modelo) = upper(?1)", mesa.getModelo()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe uma mesa com este modelo");
        }
        mesaRepository.persist(mesa);
        return mesa;
    }

    @Override
    @Transactional
    public void update(Long id, Mesa mesa) {
        Mesa mesaBanco = findById(id);
        if (mesaRepository.count("upper(modelo) = upper(?1) and id <> ?2", mesa.getModelo(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe uma mesa com este modelo");
        }
        mesaBanco.setMateriais(mesa.getMateriais());
        mesaBanco.setModelo(mesa.getModelo());
        mesaBanco.setDescricao(mesa.getDescricao());
        mesaBanco.setEstoque(mesa.getEstoque());
        mesaBanco.setPreco(mesa.getPreco());
        mesaBanco.setTamanho(mesa.getTamanho());
        mesaBanco.setCor(mesa.getCor());
        mesaBanco.setMarca(mesa.getMarca());
        mesaBanco.setFornecedor(mesa.getFornecedor());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // Mesa já vendida não pode sumir: o histórico de compras aponta para ela
        if (mesaRepository.possuiPedidos(id)) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "A mesa já aparece em pedidos e não pode ser excluída");
        }
        mesaRepository.removerDasListasDeDesejo(id);
        if (!mesaRepository.deleteById(id)) {
            throw new NotFoundException("Mesa não encontrada");
        }
    }

    @Override
    public Mesa findById(Long id) {
       Mesa mesa = mesaRepository.findById(id);
        if (mesa == null) {
            throw new NotFoundException("Mesa não encontrada");
        }
        return mesa;
    }

    @Override
    public List<Mesa> findByMaterial(String material) {
        return mesaRepository.findByMaterial(material);
    }

    @Override
    public List<Mesa> findByModelo(String modelo) {
        return mesaRepository.findByModelo(modelo);
    }

    @Override
    public List<Mesa> findAll() {
        return mesaRepository.listAll();
    }
    
}
