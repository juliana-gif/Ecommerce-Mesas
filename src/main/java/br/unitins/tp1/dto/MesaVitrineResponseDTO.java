package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Tamanho;

// DTO resumido usado na listagem/busca de produtos do e-commerce (card da vitrine).
// Não expõe dados internos como estoque exato e fornecedor.
public record MesaVitrineResponseDTO(
        Long id,
        String modelo,
        BigDecimal preco,
        Tamanho tamanho,
        String cor,
        String marca,
        Boolean disponivel) {

    public static MesaVitrineResponseDTO fromEntity(Mesa mesa) {
        return new MesaVitrineResponseDTO(
                mesa.getId(),
                mesa.getModelo(),
                mesa.getPreco(),
                mesa.getTamanho(),
                mesa.getCor().getNome(),
                mesa.getMarca().getNome(),
                mesa.getEstoque() != null && mesa.getEstoque() > 0);
    }
}
