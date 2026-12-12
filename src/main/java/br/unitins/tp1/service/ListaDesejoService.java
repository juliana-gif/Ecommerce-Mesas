package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Mesa;

// Lista de desejos do cliente logado. O clienteId vem sempre do token.
public interface ListaDesejoService {
    List<Mesa> listar(Long clienteId);
    void adicionar(Long clienteId, Long mesaId);
    void remover(Long clienteId, Long mesaId);
}
