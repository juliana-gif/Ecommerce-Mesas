package br.unitins.tp1.service;

import br.unitins.tp1.model.Pedido;

// Decisão do pagamento feita pelo administrador (simula o retorno do banco / gateway)
public interface PagamentoService {
    Pedido aprovar(Long pedidoId);
    Pedido recusar(Long pedidoId);
}
