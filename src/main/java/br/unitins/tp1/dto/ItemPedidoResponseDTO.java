package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.ItemPedido;

public record ItemPedidoResponseDTO(
        Long id,
        Long mesaId,
        String modelo,
        Integer quantidade,
        BigDecimal valorUnitario,
        BigDecimal subtotal) {

    public static ItemPedidoResponseDTO fromEntity(ItemPedido item) {
        return new ItemPedidoResponseDTO(
                item.getId(),
                item.getMesa().getId(),
                item.getMesa().getModelo(),
                item.getQuantidade(),
                item.getValorUnitario(),
                item.getSubtotal());
    }
}
