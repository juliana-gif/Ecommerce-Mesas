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

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.unitins.tp1.dto.FornecedorDTO;
import br.unitins.tp1.dto.FornecedorResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.service.FornecedorService;
import br.unitins.tp1.service.MarcaService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class FornecedorResourceTest {

    private FornecedorResource resource;
    private FornecedorService service;
    private MarcaService marcaService;
    private Marca marca;

    @BeforeEach
    void setUp() {
        service = mock(FornecedorService.class);
        marcaService = mock(MarcaService.class);

        resource = new FornecedorResource();
        resource.service = service;
        resource.marcaService = marcaService;

        marca = new Marca();
        marca.setId(1L);
        marca.setNome("Tramontina");
        when(marcaService.findById(1L)).thenReturn(marca);
    }

    private FornecedorDTO dto(Long marcaId) {
        return new FornecedorDTO("Móveis Brasil Ltda", "12345678000190", "11999990001",
                "contato@moveisbrasil.com", marcaId);
    }

    private Fornecedor fornecedor(Long id) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(id);
        fornecedor.setNome("Móveis Brasil Ltda");
        fornecedor.setCnpj("12345678000190");
        fornecedor.setTelefone("11999990001");
        fornecedor.setEmail("contato@moveisbrasil.com");
        fornecedor.setMarca(marca);
        return fornecedor;
    }

    @Test
    @DisplayName("listar: retorna 200 com todos os fornecedores")
    void listar_retorna200() {
        when(service.findAll()).thenReturn(List.of(fornecedor(1L), fornecedor(2L)));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscarPorId: fornecedor existente retorna 200")
    void buscarPorId_existente_retorna200() {
        when(service.findById(1L)).thenReturn(fornecedor(1L));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        FornecedorResponseDTO corpo = assertInstanceOf(FornecedorResponseDTO.class, response.getEntity());
        assertEquals(1L, corpo.marcaId().longValue());
    }

    @Test
    @DisplayName("buscarPorId: service devolve null -> NotFoundException (404)")
    void buscarPorId_serviceDevolveNull_lancaNotFound() {
        when(service.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("buscarPorId: service lança NotFound -> propaga")
    void buscarPorId_serviceLancaNotFound_propaga() {
        when(service.findById(99L)).thenThrow(new NotFoundException("Fornecedor não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("inserir: dados válidos retornam 201 com a marca vinculada")
    void inserir_dadosValidos_retorna201() {
        when(service.create(any(Fornecedor.class))).thenAnswer(invocation -> {
            Fornecedor criado = invocation.getArgument(0);
            criado.setId(7L);
            return criado;
        });

        Response response = resource.inserir(dto(1L));

        assertEquals(201, response.getStatus());
        FornecedorResponseDTO corpo = assertInstanceOf(FornecedorResponseDTO.class, response.getEntity());
        assertEquals(7L, corpo.id().longValue());

        ArgumentCaptor<Fornecedor> captor = ArgumentCaptor.forClass(Fornecedor.class);
        verify(service).create(captor.capture());
        assertEquals("12345678000190", captor.getValue().getCnpj());
        assertSame(marca, captor.getValue().getMarca());
    }

    @Test
    @DisplayName("inserir: marca inexistente (service devolve null) -> NotFound e não cria")
    void inserir_marcaInexistente_naoCria() {
        when(marcaService.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> resource.inserir(dto(99L)));

        verify(service, never()).create(any(Fornecedor.class));
    }

    @Test
    @DisplayName("inserir: marca inexistente (service lança NotFound) -> propaga e não cria")
    void inserir_marcaInexistenteLancaNotFound_naoCria() {
        when(marcaService.findById(99L)).thenThrow(new NotFoundException("Marca não encontrada"));

        assertThrows(NotFoundException.class, () -> resource.inserir(dto(99L)));

        verify(service, never()).create(any(Fornecedor.class));
    }

    @Test
    @DisplayName("inserir: marca já vinculada a outro fornecedor propaga conflito (409)")
    void inserir_marcaJaVinculada_propagaConflito() {
        when(service.create(any(Fornecedor.class)))
                .thenThrow(new BusinessValidationException(Response.Status.CONFLICT,
                        "Marca já vinculada a outro fornecedor"));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.inserir(dto(1L)));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("atualizar: dados válidos retornam 204")
    void atualizar_dadosValidos_retorna204() {
        Response response = resource.atualizar(2L, dto(1L));

        assertEquals(204, response.getStatus());
        ArgumentCaptor<Fornecedor> captor = ArgumentCaptor.forClass(Fornecedor.class);
        verify(service).update(eq(2L), captor.capture());
        assertSame(marca, captor.getValue().getMarca());
    }

    @Test
    @DisplayName("atualizar: marca já vinculada a outro fornecedor propaga conflito (409)")
    void atualizar_marcaJaVinculada_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Marca já vinculada a outro fornecedor"))
                .when(service).update(eq(2L), any(Fornecedor.class));

        assertThrows(BusinessValidationException.class, () -> resource.atualizar(2L, dto(1L)));
    }

    @Test
    @DisplayName("atualizar: fornecedor inexistente propaga NotFound (404)")
    void atualizar_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Fornecedor não encontrado"))
                .when(service).update(eq(99L), any(Fornecedor.class));

        assertThrows(NotFoundException.class, () -> resource.atualizar(99L, dto(1L)));
    }

    @Test
    @DisplayName("excluir: retorna 204")
    void excluir_retorna204() {
        Response response = resource.excluir(1L);

        assertEquals(204, response.getStatus());
        verify(service).delete(1L);
    }

    @Test
    @DisplayName("excluir: fornecedor com mesas vinculadas propaga conflito (409)")
    void excluir_comMesas_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Fornecedor possui mesas vinculadas"))
                .when(service).delete(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.excluir(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("excluir: fornecedor inexistente propaga NotFound (404)")
    void excluir_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Fornecedor não encontrado")).when(service).delete(99L);

        assertThrows(NotFoundException.class, () -> resource.excluir(99L));
    }
}
