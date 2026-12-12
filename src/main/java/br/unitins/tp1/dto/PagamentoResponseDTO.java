package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.unitins.tp1.model.FormaPagamento;
import br.unitins.tp1.model.Pagamento;
import br.unitins.tp1.model.StatusPagamento;

public record PagamentoResponseDTO(
        Long id,
        BigDecimal valor,
        LocalDateTime dataPagamento,
        FormaPagamento forma,
        StatusPagamento status) {

    public static PagamentoResponseDTO fromEntity(Pagamento pagamento) {
        if (pagamento == null) {
            return null;
        }
        return new PagamentoResponseDTO(
                pagamento.getId(),
                pagamento.getValor(),
                pagamento.getDataPagamento(),
                pagamento.getForma(),
                pagamento.getStatus());
    }
}
