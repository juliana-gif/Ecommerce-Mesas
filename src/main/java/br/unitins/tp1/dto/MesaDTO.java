package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;

import br.unitins.tp1.model.Tamanho;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record MesaDTO(
        @NotEmpty(message = "Informe ao menos um material")
        List<@NotNull(message = "O ID do material deve ser informado") Long> materiaisIds,
        @NotBlank(message = "O modelo deve ser informado")
        @Size(min = 5, max=30, message = "O modelo deve ter entre 5 e 30 caracteres")
        String modelo,
        @NotBlank(message = "A descrição deve ser informada")
        @Size(min = 10, max=100, message = "A descrição deve ter entre 10 e 100 caracteres")
        String descricao,
        @NotNull(message = "O estoque deve ser informado")
        @PositiveOrZero(message = "O estoque não pode ser negativo")
        Integer estoque,
        @NotNull(message = "O preço deve ser informado")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
        BigDecimal preco,
        @NotNull(message = "O tamanho deve ser informado")
        Tamanho tamanho,
        @NotNull(message = "A cor deve ser informada")
        Long corId,
        @NotNull(message = "A marca deve ser informada")
        Long marcaId,

        @NotNull(message = "O fornecedor deve ser informado")
        Long fornecedorId

    ) {
}
