package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;

import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Tamanho;

public record MesaResponseDTO(
    Long id,
    List<MaterialResponseDTO> materiais,
    String modelo,
    String descricao,
    Integer estoque,
    BigDecimal preco,
    Tamanho tamanho,
    CorResponseDTO cor,
    MarcaResponseDTO marca,
    Long fornecedorId
) {
    
    public static MesaResponseDTO fromEntity(Mesa mesa) {
        return new MesaResponseDTO(
            mesa.getId(),
            mesa.getMateriais().stream().map(MaterialResponseDTO::fromEntity).toList(),
            mesa.getModelo(),
            mesa.getDescricao(),
            mesa.getEstoque(),
            mesa.getPreco(),
            mesa.getTamanho(),
            CorResponseDTO.fromEntity(mesa.getCor()),
            MarcaResponseDTO.fromEntity(mesa.getMarca()),
            mesa.getFornecedor().getId()
        
        );
    }
}