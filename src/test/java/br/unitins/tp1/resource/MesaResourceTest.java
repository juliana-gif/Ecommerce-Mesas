package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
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
import org.mockito.ArgumentCaptor;

import br.unitins.tp1.dto.MesaDTO;
import br.unitins.tp1.dto.MesaResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Cor;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.model.Material;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Tamanho;
import br.unitins.tp1.service.CorService;
import br.unitins.tp1.service.FornecedorService;
import br.unitins.tp1.service.MarcaService;
import br.unitins.tp1.service.MaterialService;
import br.unitins.tp1.service.MesaService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class MesaResourceTest {

    private MesaResource resource;
    private MesaService service;
    private FornecedorService fornecedorService;
    private CorService corService;
    private MarcaService marcaService;
    private MaterialService materialService;

    private Cor cor;
    private Marca marca;
    private Fornecedor fornecedor;
    private Material material;

    @BeforeEach
    void setUp() {
        service = mock(MesaService.class);
        fornecedorService = mock(FornecedorService.class);
        corService = mock(CorService.class);
        marcaService = mock(MarcaService.class);
        materialService = mock(MaterialService.class);

        // Os campos @Inject são package-private, então o teste (mesmo pacote) injeta os mocks direto
        resource = new MesaResource();
        resource.service = service;
        resource.fornecedorService = fornecedorService;
        resource.corService = corService;
        resource.marcaService = marcaService;
        resource.materialService = materialService;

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

        when(corService.findById(1L)).thenReturn(cor);
        when(marcaService.findById(1L)).thenReturn(marca);
        when(fornecedorService.findById(1L)).thenReturn(fornecedor);
        when(materialService.findById(1L)).thenReturn(material);
    }

    // ---------- helpers ----------

    private MesaDTO dto(Long corId, Long marcaId, Long fornecedorId, List<Long> materiaisIds) {
        return new MesaDTO(materiaisIds, "Treliça", "Mesa de jantar com estrutura em metalon",
                10, new BigDecimal("1899.90"), Tamanho.GRANDE, corId, marcaId, fornecedorId);
    }

    private MesaDTO dtoValido() {
        return dto(1L, 1L, 1L, List.of(1L));
    }

    private Mesa mesa(Long id, String modelo) {
        Mesa mesa = new Mesa();
        mesa.setId(id);
        mesa.setModelo(modelo);
        mesa.setDescricao("Mesa de jantar com estrutura em metalon");
        mesa.setEstoque(10);
        mesa.setPreco(new BigDecimal("1899.90"));
        mesa.setTamanho(Tamanho.GRANDE);
        mesa.setCor(cor);
        mesa.setMarca(marca);
        mesa.setFornecedor(fornecedor);
        mesa.setMateriais(new ArrayList<>(List.of(material)));
        return mesa;
    }

    // ---------- GET ----------

    @Test
    @DisplayName("listar: retorna 200 com todas as mesas")
    void listar_retorna200ComTodasAsMesas() {
        when(service.findAll()).thenReturn(List.of(mesa(1L, "Treliça"), mesa(2L, "Ripada")));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscarPorId: mesa existente retorna 200")
    void buscarPorId_existente_retorna200() {
        when(service.findById(1L)).thenReturn(mesa(1L, "Treliça"));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        MesaResponseDTO corpo = assertInstanceOf(MesaResponseDTO.class, response.getEntity());
        assertEquals("Treliça", corpo.modelo());
    }

    @Test
    @DisplayName("buscarPorId: mesa inexistente propaga NotFoundException (404)")
    void buscarPorId_inexistente_propagaNotFound() {
        when(service.findById(99L)).thenThrow(new NotFoundException("Mesa não encontrada"));

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("buscarPorModelo: delega ao service e retorna 200")
    void buscarPorModelo_retorna200() {
        when(service.findByModelo("Trel")).thenReturn(List.of(mesa(1L, "Treliça")));

        Response response = resource.buscarPorModelo("Trel");

        assertEquals(200, response.getStatus());
        assertEquals(1, ((List<?>) response.getEntity()).size());
        verify(service).findByModelo("Trel");
    }

    @Test
    @DisplayName("buscarPorMaterial: delega ao service e retorna 200")
    void buscarPorMaterial_retorna200() {
        when(service.findByMaterial("Metalon")).thenReturn(List.of(mesa(1L, "Treliça")));

        Response response = resource.buscarPorMaterial("Metalon");

        assertEquals(200, response.getStatus());
        assertEquals(1, ((List<?>) response.getEntity()).size());
        verify(service).findByMaterial("Metalon");
    }

    // ---------- POST ----------

    @Test
    @DisplayName("inserir: dados válidos retornam 201 e a mesa é montada com todos os relacionamentos")
    void inserir_dadosValidos_retorna201EMontaMesa() {
        when(service.create(any(Mesa.class))).thenAnswer(invocation -> {
            Mesa criada = invocation.getArgument(0);
            criada.setId(5L);
            return criada;
        });

        Response response = resource.inserir(dtoValido());

        assertEquals(201, response.getStatus());
        MesaResponseDTO corpo = assertInstanceOf(MesaResponseDTO.class, response.getEntity());
        assertEquals(5L, corpo.id().longValue());
        assertEquals("Treliça", corpo.modelo());

        ArgumentCaptor<Mesa> captor = ArgumentCaptor.forClass(Mesa.class);
        verify(service).create(captor.capture());
        Mesa enviada = captor.getValue();
        assertEquals("Treliça", enviada.getModelo());
        assertEquals(10, enviada.getEstoque().intValue());
        assertEquals(new BigDecimal("1899.90"), enviada.getPreco());
        assertEquals(Tamanho.GRANDE, enviada.getTamanho());
        assertSame(cor, enviada.getCor());
        assertSame(marca, enviada.getMarca());
        assertSame(fornecedor, enviada.getFornecedor());
        assertEquals(1, enviada.getMateriais().size());
        assertSame(material, enviada.getMateriais().get(0));
    }

    @Test
    @DisplayName("inserir: mesa com o mesmo modelo propaga conflito (409) e não devolve 201")
    void inserir_modeloDuplicado_propagaConflito() {
        when(service.create(any(Mesa.class)))
                .thenThrow(new BusinessValidationException(Response.Status.CONFLICT,
                        "Já existe uma mesa com este modelo"));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.inserir(dtoValido()));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Já existe uma mesa com este modelo", erro.getMessage());
    }

    @Test
    @DisplayName("inserir: cor inexistente propaga NotFound e a mesa não é criada")
    void inserir_corInexistente_naoCriaMesa() {
        when(corService.findById(99L)).thenThrow(new NotFoundException("Cor não encontrada"));

        assertThrows(NotFoundException.class, () -> resource.inserir(dto(99L, 1L, 1L, List.of(1L))));

        verify(service, never()).create(any(Mesa.class));
    }

    @Test
    @DisplayName("inserir: marca inexistente propaga NotFound e a mesa não é criada")
    void inserir_marcaInexistente_naoCriaMesa() {
        when(marcaService.findById(99L)).thenThrow(new NotFoundException("Marca não encontrada"));

        assertThrows(NotFoundException.class, () -> resource.inserir(dto(1L, 99L, 1L, List.of(1L))));

        verify(service, never()).create(any(Mesa.class));
    }

    @Test
    @DisplayName("inserir: fornecedor inexistente propaga NotFound e a mesa não é criada")
    void inserir_fornecedorInexistente_naoCriaMesa() {
        when(fornecedorService.findById(99L)).thenThrow(new NotFoundException("Fornecedor não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.inserir(dto(1L, 1L, 99L, List.of(1L))));

        verify(service, never()).create(any(Mesa.class));
    }

    @Test
    @DisplayName("inserir: material inexistente propaga NotFound e a mesa não é criada")
    void inserir_materialInexistente_naoCriaMesa() {
        when(materialService.findById(99L)).thenThrow(new NotFoundException("Material não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.inserir(dto(1L, 1L, 1L, List.of(1L, 99L))));

        verify(service, never()).create(any(Mesa.class));
    }

    // ---------- PUT ----------

    @Test
    @DisplayName("atualizar: dados válidos retornam 204 e chamam update com o id da URL")
    void atualizar_dadosValidos_retorna204() {
        Response response = resource.atualizar(3L, dtoValido());

        assertEquals(204, response.getStatus());
        ArgumentCaptor<Mesa> captor = ArgumentCaptor.forClass(Mesa.class);
        verify(service).update(eq(3L), captor.capture());
        assertEquals("Treliça", captor.getValue().getModelo());
        assertSame(cor, captor.getValue().getCor());
    }

    @Test
    @DisplayName("atualizar: mesa inexistente propaga NotFoundException (404)")
    void atualizar_mesaInexistente_propagaNotFound() {
        doThrow(new NotFoundException("Mesa não encontrada")).when(service).update(eq(99L), any(Mesa.class));

        assertThrows(NotFoundException.class, () -> resource.atualizar(99L, dtoValido()));
    }

    @Test
    @DisplayName("atualizar: modelo já usado por outra mesa propaga conflito (409)")
    void atualizar_modeloDuplicado_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Já existe uma mesa com este modelo"))
                .when(service).update(eq(3L), any(Mesa.class));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.atualizar(3L, dtoValido()));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("atualizar: cor inexistente propaga NotFound e não chama update")
    void atualizar_corInexistente_naoAtualiza() {
        when(corService.findById(99L)).thenThrow(new NotFoundException("Cor não encontrada"));

        assertThrows(NotFoundException.class, () -> resource.atualizar(3L, dto(99L, 1L, 1L, List.of(1L))));

        verify(service, never()).update(eq(3L), any(Mesa.class));
    }

    // ---------- DELETE ----------

    @Test
    @DisplayName("excluir: retorna 204 e chama delete com o id")
    void excluir_retorna204() {
        Response response = resource.excluir(1L);

        assertEquals(204, response.getStatus());
        verify(service).delete(1L);
    }

    @Test
    @DisplayName("excluir: mesa inexistente propaga NotFoundException (404)")
    void excluir_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Mesa não encontrada")).when(service).delete(99L);

        assertThrows(NotFoundException.class, () -> resource.excluir(99L));
    }
}
