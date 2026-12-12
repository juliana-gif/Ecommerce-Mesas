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

import br.unitins.tp1.dto.MaterialDTO;
import br.unitins.tp1.dto.MaterialResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Material;
import br.unitins.tp1.service.MaterialService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class MaterialResourceTest {

    private MaterialResource resource;
    private MaterialService service;

    @BeforeEach
    void setUp() {
        service = mock(MaterialService.class);
        resource = new MaterialResource();
        resource.service = service;
    }

    private Material material(Long id, String nome) {
        Material material = new Material();
        material.setId(id);
        material.setNome(nome);
        return material;
    }

    @Test
    @DisplayName("listar: retorna 200 com todos os materiais")
    void listar_retorna200() {
        when(service.findAll()).thenReturn(List.of(material(1L, "Metalon"), material(2L, "Pinus")));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscarPorId: material existente retorna 200")
    void buscarPorId_existente_retorna200() {
        when(service.findById(1L)).thenReturn(material(1L, "Metalon"));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        MaterialResponseDTO corpo = assertInstanceOf(MaterialResponseDTO.class, response.getEntity());
        assertEquals("Metalon", corpo.nome());
    }

    @Test
    @DisplayName("buscarPorId: service devolve null -> NotFoundException (404)")
    void buscarPorId_serviceDevolveNull_lancaNotFound() {
        when(service.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("inserir: dados válidos retornam 201 e enviam o nome ao service")
    void inserir_dadosValidos_retorna201() {
        when(service.create(any(Material.class))).thenAnswer(invocation -> {
            Material criado = invocation.getArgument(0);
            criado.setId(6L);
            return criado;
        });

        Response response = resource.inserir(new MaterialDTO("Acrílico"));

        assertEquals(201, response.getStatus());
        MaterialResponseDTO corpo = assertInstanceOf(MaterialResponseDTO.class, response.getEntity());
        assertEquals(6L, corpo.id().longValue());

        ArgumentCaptor<Material> captor = ArgumentCaptor.forClass(Material.class);
        verify(service).create(captor.capture());
        assertEquals("Acrílico", captor.getValue().getNome());
    }

    @Test
    @DisplayName("atualizar: retorna 204 e chama update com o id da URL")
    void atualizar_retorna204() {
        Response response = resource.atualizar(2L, new MaterialDTO("Pinus"));

        assertEquals(204, response.getStatus());
        verify(service).update(eq(2L), any(Material.class));
    }

    @Test
    @DisplayName("atualizar: material inexistente propaga NotFound (404)")
    void atualizar_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Material não encontrado")).when(service).update(eq(99L), any(Material.class));

        assertThrows(NotFoundException.class, () -> resource.atualizar(99L, new MaterialDTO("Pinus")));
    }

    @Test
    @DisplayName("excluir: retorna 204")
    void excluir_retorna204() {
        Response response = resource.excluir(1L);

        assertEquals(204, response.getStatus());
        verify(service).delete(1L);
    }

    @Test
    @DisplayName("excluir: material usado por mesas propaga conflito (409)")
    void excluir_materialEmUso_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Material possui mesas vinculadas"))
                .when(service).delete(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.excluir(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("excluir: material inexistente propaga NotFound (404)")
    void excluir_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Material não encontrado")).when(service).delete(99L);

        assertThrows(NotFoundException.class, () -> resource.excluir(99L));
    }
}
