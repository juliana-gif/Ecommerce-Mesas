package br.unitins.tp1.dto;

import java.util.List;

import br.unitins.tp1.model.FormaPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CriarPedidoDTO(
        @NotEmpty(message = "O pedido deve ter ao menos um item")
        List<@NotNull(message = "O item não pode ser nulo") @Valid ItemPedidoDTO> itens,
        @NotNull(message = "O endereço de entrega deve ser informado")
        Long enderecoId,
        @NotNull(message = "A forma de pagamento deve ser informada")
        FormaPagamento formaPagamento) {
}
