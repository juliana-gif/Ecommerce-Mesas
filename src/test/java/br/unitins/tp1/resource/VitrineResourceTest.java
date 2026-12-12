package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.MesaDetalheResponseDTO;
import br.unitins.tp1.dto.MesaVitrineResponseDTO;
import br.unitins.tp1.model.Cor;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.model.Material;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Tamanho;
import br.unitins.tp1.service.MesaService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class VitrineResourceTest {

    private VitrineResource resource;
    private MesaService service;

    private Cor cor;
    private Marca marca;
    private Fornecedor fornecedor;
    private Material material;

    @BeforeEach
    void setUp() {
        service = mock(MesaService.class);

        resource = new VitrineResource();
        resource.service = service;

        cor = new Cor();
        cor.setId(1L);
        cor.setNome("Preto");

        marca = new Marca();
        marca.setId(1L);
        marca.setNome("Etna");

        fornecedor = new Fornecedor();
        fornecedor.setId(1L);
        fornecedor.setNome("Móveis Brasil");
        fornecedor.setMarca(marca);

        material = new Material();
        material.setId(1L);
        material.setNome("Metalon");
    }

    // ---------- helpers ----------

    private Mesa mesa(Long id, String modelo, Integer estoque) {
        Mesa mesa = new Mesa();
        mesa.setId(id);
        mesa.setModelo(modelo);
        mesa.setDescricao("Mesa de jantar com estrutura em metalon");
        mesa.setEstoque(estoque);
        mesa.setPreco(new BigDecimal("1899.90"));
        mesa.setTamanho(Tamanho.GRANDE);
        mesa.setCor(cor);
        mesa.setMarca(marca);
        mesa.setFornecedor(fornecedor);
        mesa.setMateriais(new ArrayList<>(List.of(material)));
        return mesa;
    }

    // ---------- GET /vitrine/mesas ----------

    @Test
    @DisplayName("buscar: sem filtro retorna 200 com todas as mesas no DTO da vitrine")
    void buscar_semFiltro_retornaTodas() {
        when(service.findAll()).thenReturn(List.of(mesa(1L, "Treliça", 10), mesa(2L, "Ripada", 5)));

        Response response = resource.buscar(null);

        assertEquals(200, response.getStatus());
        List<?> corpo = (List<?>) response.getEntity();
        assertEquals(2, corpo.size());
        MesaVitrineResponseDTO primeira = assertInstanceOf(MesaVitrineResponseDTO.class, corpo.get(0));
        assertEquals("Treliça", primeira.modelo());
        assertEquals(new BigDecimal("1899.90"), primeira.preco());
        assertEquals("Preto", primeira.cor());
        assertEquals("Etna", primeira.marca());
        assertTrue(primeira.disponivel());
        verify(service, never()).findByModelo(null);
    }

    @Test
    @DisplayName("buscar: filtro em branco é tratado como sem filtro")
    void buscar_filtroEmBranco_retornaTodas() {
        when(service.findAll()).thenReturn(List.of(mesa(1L, "Treliça", 10)));

        Response response = resource.buscar("   ");

        assertEquals(1, ((List<?>) response.getEntity()).size());
        verify(service).findAll();
    }

    @Test
    @DisplayName("buscar: com modelo delega ao findByModelo")
    void buscar_comModelo_delegaFindByModelo() {
        when(service.findByModelo("Trel")).thenReturn(List.of(mesa(1L, "Treliça", 10)));

        Response response = resource.buscar("Trel");

        assertEquals(200, response.getStatus());
        assertEquals(1, ((List<?>) response.getEntity()).size());
        verify(service).findByModelo("Trel");
        verify(service, never()).findAll();
    }

    @Test
    @DisplayName("buscar: mesa sem estoque aparece como indisponível")
    void buscar_semEstoque_indisponivel() {
        when(service.findAll()).thenReturn(List.of(mesa(1L, "Treliça", 0)));

        Response response = resource.buscar(null);

        MesaVitrineResponseDTO dto = (MesaVitrineResponseDTO) ((List<?>) response.getEntity()).get(0);
        assertFalse(dto.disponivel());
    }

    // ---------- GET /vitrine/mesas/{id} ----------

    @Test
    @DisplayName("buscarPorId: retorna 200 com o DTO de detalhe")
    void buscarPorId_existente_retornaDetalhe() {
        when(service.findById(1L)).thenReturn(mesa(1L, "Treliça", 10));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        MesaDetalheResponseDTO corpo = assertInstanceOf(MesaDetalheResponseDTO.class, response.getEntity());
        assertEquals("Treliça", corpo.modelo());
        assertEquals("Mesa de jantar com estrutura em metalon", corpo.descricao());
        assertEquals(new BigDecimal("1899.90"), corpo.preco());
        assertEquals(1, corpo.materiais().size());
        assertEquals("Metalon", corpo.materiais().get(0));
        assertEquals("Preto", corpo.cor());
        assertEquals("Etna", corpo.marca());
        assertTrue(corpo.disponivel());
    }

    @Test
    @DisplayName("buscarPorId: mesa inexistente propaga NotFoundException (404)")
    void buscarPorId_inexistente_propagaNotFound() {
        when(service.findById(99L)).thenThrow(new NotFoundException("Mesa não encontrada"));

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }
}
