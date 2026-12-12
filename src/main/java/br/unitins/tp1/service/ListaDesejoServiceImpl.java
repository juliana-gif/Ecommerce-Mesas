package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ListaDesejoServiceImpl implements ListaDesejoService {

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    MesaRepository mesaRepository;

    @Inject
    MesaService mesaService;

    @Override
    public List<Mesa> listar(Long clienteId) {
        return mesaRepository.findListaDesejos(clienteId);
    }

    // Adicionar uma mesa que já está na lista não dá erro: o Set simplesmente a mantém uma vez só
    @Override
    @Transactional
    public void adicionar(Long clienteId, Long mesaId) {
        Cliente cliente = buscarCliente(clienteId);
        Mesa mesa = mesaService.findById(mesaId);
        cliente.getListaDesejos().add(mesa);
    }

    @Override
    @Transactional
    public void remover(Long clienteId, Long mesaId) {
        Cliente cliente = buscarCliente(clienteId);
        boolean removida = cliente.getListaDesejos().removeIf(mesa -> mesa.getId().equals(mesaId));
        if (!removida) {
            throw new NotFoundException("Mesa não está na lista de desejos");
        }
    }

    private Cliente buscarCliente(Long clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId);
        if (cliente == null) {
            throw new NotFoundException("Cliente não encontrado");
        }
        return cliente;
    }
}
