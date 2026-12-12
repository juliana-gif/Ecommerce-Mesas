package br.unitins.tp1.service;

import java.time.LocalDateTime;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.repository.PedidoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PagamentoServiceImpl implements PagamentoService {

    @Inject
    PedidoRepository pedidoRepository;

    @Override
    @Transactional
    public Pedido aprovar(Long pedidoId) {
        Pedido pedido = obterPendente(pedidoId);
        pedido.getPagamento().setStatus(StatusPagamento.APROVADO);
        pedido.getPagamento().setDataPagamento(LocalDateTime.now());
        pedido.setStatus(StatusPedido.PAGO);
        return pedido;
    }

    // Pagamento recusado cancela o pedido e devolve as mesas ao estoque
    @Override
    @Transactional
    public Pedido recusar(Long pedidoId) {
        Pedido pedido = obterPendente(pedidoId);
        pedido.getPagamento().setStatus(StatusPagamento.RECUSADO);
        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.devolverEstoque();
        return pedido;
    }

    private Pedido obterPendente(Long pedidoId) {
        Pedido pedido = pedidoRepository.findByIdComDetalhes(pedidoId);
        if (pedido == null) {
            throw new NotFoundException("Pedido não encontrado");
        }
        if (pedido.getStatus() != StatusPedido.ABERTO
                || pedido.getPagamento() == null
                || pedido.getPagamento().getStatus() != StatusPagamento.PENDENTE) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "O pedido não está aguardando decisão de pagamento");
        }
        return pedido;
    }
}
