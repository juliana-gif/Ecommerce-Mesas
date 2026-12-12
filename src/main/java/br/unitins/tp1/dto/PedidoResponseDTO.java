package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;

public record PedidoResponseDTO(
        Long id,
        String numero,
        LocalDateTime dataPedido,
        BigDecimal valorTotal,
        StatusPedido status,
        String enderecoEntrega,
        Long compradorId,
        String compradorLogin,
        List<ItemPedidoResponseDTO> itens,
        PagamentoResponseDTO pagamento) {

    public static PedidoResponseDTO fromEntity(Pedido pedido) {
        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getNumero(),
                pedido.getDataPedido(),
                pedido.getValorTotal(),
                pedido.getStatus(),
                pedido.getEnderecoEntrega(),
                pedido.getComprador().getId(),
                pedido.getComprador().getLogin(),
                pedido.getItens().stream().map(ItemPedidoResponseDTO::fromEntity).toList(),
                PagamentoResponseDTO.fromEntity(pedido.getPagamento()));
    }
}
