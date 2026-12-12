package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Material;
import br.unitins.tp1.repository.MaterialRepository;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class MaterialServiceImplTest {

    private MaterialServiceImpl service;
    private MaterialRepository materialRepository;
    private MesaRepository mesaRepository;

    @BeforeEach
    void setUp() {
        materialRepository = mock(MaterialRepository.class);
        mesaRepository = mock(MesaRepository.class);

        service = new MaterialServiceImpl();
        service.materialRepository = materialRepository;
        service.mesaRepository = mesaRepository;
    }

    private Material material(Long id, String nome) {
        Material material = new Material();
        material.setId(id);
        material.setNome(nome);
        return material;
    }

    // ---------- create ----------

    @Test
    @DisplayName("create: material com nome novo é persistido e devolvido")
    void create_nomeNovo_persiste() {
        Material novo = material(null, "Metalon");

        assertSame(novo, service.create(novo));
        verify(materialRepository).persist(novo);
    }

    @Test
    @DisplayName("create: nome já existente lança conflito (409) e não persiste")
    void create_nomeDuplicado_lancaConflito() {
        when(materialRepository.count("upper(nome) = upper(?1)", "Metalon")).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(material(null, "Metalon")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Já existe um material com este nome", erro.getMessage());
        verify(materialRepository, never()).persist(any(Material.class));
    }

    // ---------- update ----------

    @Test
    @DisplayName("update: copia o nome para o material persistido")
    void update_atualizaNome() {
        Material persistido = material(1L, "Metalon");
        when(materialRepository.findById(1L)).thenReturn(persistido);

        service.update(1L, material(null, "Aço inox"));

        assertEquals("Aço inox", persistido.getNome());
    }

    @Test
    @DisplayName("update: material inexistente lança NotFound (404)")
    void update_inexistente_lancaNotFound() {
        when(materialRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.update(99L, material(null, "Pinus")));
    }

    @Test
    @DisplayName("update: nome usado por outro material lança conflito (409) e não altera")
    void update_nomeDeOutroMaterial_lancaConflito() {
        Material persistido = material(1L, "Metalon");
        when(materialRepository.findById(1L)).thenReturn(persistido);
        when(materialRepository.count("upper(nome) = upper(?1) and id <> ?2", "Pinus", 1L)).thenReturn(1L);

        assertThrows(BusinessValidationException.class, () -> service.update(1L, material(null, "Pinus")));

        assertEquals("Metalon", persistido.getNome());
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete: material usado por mesas lança conflito (409) e não exclui")
    void delete_materialEmUso_lancaConflito() {
        when(mesaRepository.countByMaterial(1L)).thenReturn(2L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        verify(materialRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete: material inexistente lança NotFound (404)")
    void delete_inexistente_lancaNotFound() {
        when(materialRepository.deleteById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    @Test
    @DisplayName("delete: material sem vínculo é excluído")
    void delete_semVinculo_exclui() {
        when(materialRepository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(materialRepository).deleteById(1L);
    }

    // ---------- consultas ----------

    @Test
    @DisplayName("findById: devolve o material existente")
    void findById_existente() {
        Material material = material(1L, "Metalon");
        when(materialRepository.findById(1L)).thenReturn(material);

        assertSame(material, service.findById(1L));
    }

    @Test
    @DisplayName("findById: inexistente lança NotFound (404)")
    void findById_inexistente_lancaNotFound() {
        when(materialRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("findAll: devolve todos os materiais")
    void findAll_devolveLista() {
        when(materialRepository.listAll()).thenReturn(List.of(material(1L, "Metalon"), material(2L, "Pinus")));

        assertEquals(2, service.findAll().size());
    }
}
