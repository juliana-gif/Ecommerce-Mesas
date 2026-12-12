package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.unitins.tp1.dto.MarcaDTO;
import br.unitins.tp1.dto.MarcaResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.service.MarcaService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class MarcaResourceTest {

    private MarcaResource resource;
    private MarcaService service;

    @BeforeEach
    void setUp() {
        service = mock(MarcaService.class);
        resource = new MarcaResource();
        resource.service = service;
    }

    private Marca marca(Long id, String nome, String pais) {
        Marca marca = new Marca();
        marca.setId(id);
        marca.setNome(nome);
        marca.setPaisOrigem(pais);
        return marca;
    }

    @Test
    @DisplayName("listar: retorna 200 com todas as marcas")
    void listar_retorna200() {
        when(service.findAll()).thenReturn(List.of(marca(1L, "Tramontina", "Brasil"), marca(2L, "IKEA", "Suécia")));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscarPorId: marca existente retorna 200")
    void buscarPorId_existente_retorna200() {
        when(service.findById(1L)).thenReturn(marca(1L, "Tramontina", "Brasil"));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        MarcaResponseDTO corpo = assertInstanceOf(MarcaResponseDTO.class, response.getEntity());
        assertEquals("Tramontina", corpo.nome());
        assertEquals("Brasil", corpo.paisOrigem());
    }

    @Test
    @DisplayName("buscarPorId: service devolve null -> NotFoundException (404)")
    void buscarPorId_serviceDevolveNull_lancaNotFound() {
        when(service.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("inserir: dados válidos retornam 201 e enviam os campos ao service")
    void inserir_dadosValidos_retorna201() {
        when(service.create(any(Marca.class))).thenAnswer(invocation -> {
            Marca criada = invocation.getArgument(0);
            criada.setId(4L);
            return criada;
        });

        Response response = resource.inserir(new MarcaDTO("Madesa", "Brasil"));

        assertEquals(201, response.getStatus());
        MarcaResponseDTO corpo = assertInstanceOf(MarcaResponseDTO.class, response.getEntity());
        assertEquals(4L, corpo.id().longValue());

        ArgumentCaptor<Marca> captor = ArgumentCaptor.forClass(Marca.class);
        verify(service).create(captor.capture());
        assertEquals("Madesa", captor.getValue().getNome());
        assertEquals("Brasil", captor.getValue().getPaisOrigem());
    }

    @Test
    @DisplayName("atualizar: retorna 204 e chama update com o id da URL")
    void atualizar_retorna204() {
        Response response = resource.atualizar(2L, new MarcaDTO("IKEA", "Suécia"));

        assertEquals(204, response.getStatus());
        verify(service).update(eq(2L), any(Marca.class));
    }

    @Test
    @DisplayName("atualizar: marca inexistente propaga NotFound (404)")
    void atualizar_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Marca não encontrada")).when(service).update(eq(99L), any(Marca.class));

        assertThrows(NotFoundException.class, () -> resource.atualizar(99L, new MarcaDTO("IKEA", "Suécia")));
    }

    @Test
    @DisplayName("excluir: retorna 204")
    void excluir_retorna204() {
        Response response = resource.excluir(1L);

        assertEquals(204, response.getStatus());
        verify(service).delete(1L);
    }

    @Test
    @DisplayName("excluir: marca usada por fornecedor ou mesa propaga conflito (409)")
    void excluir_marcaEmUso_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT,
                "Marca possui fornecedor ou mesas vinculados")).when(service).delete(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.excluir(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("excluir: marca inexistente propaga NotFound (404)")
    void excluir_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Marca não encontrada")).when(service).delete(99L);

        assertThrows(NotFoundException.class, () -> resource.excluir(99L));
    }
}
