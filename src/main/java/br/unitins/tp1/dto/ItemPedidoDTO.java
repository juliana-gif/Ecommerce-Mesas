package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoDTO(
        @NotNull(message = "A mesa deve ser informada")
        Long mesaId,
        @NotNull(message = "A quantidade deve ser informada")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade) {
}
