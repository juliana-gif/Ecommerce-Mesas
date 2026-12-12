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

import br.unitins.tp1.dto.CorDTO;
import br.unitins.tp1.dto.CorResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Cor;
import br.unitins.tp1.service.CorService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class CorResourceTest {

    private CorResource resource;
    private CorService service;

    @BeforeEach
    void setUp() {
        service = mock(CorService.class);
        resource = new CorResource();
        resource.service = service;
    }

    private Cor cor(Long id, String nome, String hex) {
        Cor cor = new Cor();
        cor.setId(id);
        cor.setNome(nome);
        cor.setCodigoHexadecimal(hex);
        return cor;
    }

    @Test
    @DisplayName("listar: retorna 200 com todas as cores")
    void listar_retorna200() {
        when(service.findAll()).thenReturn(List.of(cor(1L, "Preto", "#000000"), cor(2L, "Branco", "#FFFFFF")));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscarPorId: cor existente retorna 200")
    void buscarPorId_existente_retorna200() {
        when(service.findById(1L)).thenReturn(cor(1L, "Preto", "#000000"));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        CorResponseDTO corpo = assertInstanceOf(CorResponseDTO.class, response.getEntity());
        assertEquals("Preto", corpo.nome());
        assertEquals("#000000", corpo.codigoHexadecimal());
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
        when(service.findById(99L)).thenThrow(new NotFoundException("Cor não encontrada"));

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("inserir: dados válidos retornam 201 e enviam os campos ao service")
    void inserir_dadosValidos_retorna201() {
        when(service.create(any(Cor.class))).thenAnswer(invocation -> {
            Cor criada = invocation.getArgument(0);
            criada.setId(3L);
            return criada;
        });

        Response response = resource.inserir(new CorDTO("Marrom", "#8B4513"));

        assertEquals(201, response.getStatus());
        CorResponseDTO corpo = assertInstanceOf(CorResponseDTO.class, response.getEntity());
        assertEquals(3L, corpo.id().longValue());

        ArgumentCaptor<Cor> captor = ArgumentCaptor.forClass(Cor.class);
        verify(service).create(captor.capture());
        assertEquals("Marrom", captor.getValue().getNome());
        assertEquals("#8B4513", captor.getValue().getCodigoHexadecimal());
    }

    @Test
    @DisplayName("atualizar: retorna 204 e chama update com o id da URL")
    void atualizar_retorna204() {
        Response response = resource.atualizar(2L, new CorDTO("Cinza", "#808080"));

        assertEquals(204, response.getStatus());
        ArgumentCaptor<Cor> captor = ArgumentCaptor.forClass(Cor.class);
        verify(service).update(eq(2L), captor.capture());
        assertEquals("Cinza", captor.getValue().getNome());
    }

    @Test
    @DisplayName("atualizar: cor inexistente propaga NotFound (404)")
    void atualizar_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Cor não encontrada")).when(service).update(eq(99L), any(Cor.class));

        assertThrows(NotFoundException.class, () -> resource.atualizar(99L, new CorDTO("Cinza", "#808080")));
    }

    @Test
    @DisplayName("excluir: retorna 204")
    void excluir_retorna204() {
        Response response = resource.excluir(1L);

        assertEquals(204, response.getStatus());
        verify(service).delete(1L);
    }

    @Test
    @DisplayName("excluir: cor usada por mesas propaga conflito (409)")
    void excluir_corEmUso_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Cor possui mesas vinculadas"))
                .when(service).delete(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.excluir(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("excluir: cor inexistente propaga NotFound (404)")
    void excluir_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Cor não encontrada")).when(service).delete(99L);

        assertThrows(NotFoundException.class, () -> resource.excluir(99L));
    }
}
