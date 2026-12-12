package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;

import br.unitins.tp1.model.Material;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Tamanho;

// DTO da página de detalhe do produto no e-commerce.
// Não reaproveita os DTOs dos CRUDs administrativos (CorResponseDTO, MarcaResponseDTO, MaterialResponseDTO):
// devolve só o que o cliente precisa ver, sem ids internos, estoque exato ou fornecedor.
public record MesaDetalheResponseDTO(
        Long id,
        String modelo,
        String descricao,
        BigDecimal preco,
        Tamanho tamanho,
        List<String> materiais,
        String cor,
        String codigoHexadecimalCor,
        String marca,
        Boolean disponivel) {

    public static MesaDetalheResponseDTO fromEntity(Mesa mesa) {
        return new MesaDetalheResponseDTO(
                mesa.getId(),
                mesa.getModelo(),
                mesa.getDescricao(),
                mesa.getPreco(),
                mesa.getTamanho(),
                mesa.getMateriais().stream().map(Material::getNome).toList(),
                mesa.getCor().getNome(),
                mesa.getCor().getCodigoHexadecimal(),
                mesa.getMarca().getNome(),
                mesa.getEstoque() != null && mesa.getEstoque() > 0);
    }
}
