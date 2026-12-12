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
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.repository.FornecedorRepository;
import br.unitins.tp1.repository.MarcaRepository;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class MarcaServiceImplTest {

    private MarcaServiceImpl service;
    private MarcaRepository marcaRepository;
    private MesaRepository mesaRepository;
    private FornecedorRepository fornecedorRepository;

    @BeforeEach
    void setUp() {
        marcaRepository = mock(MarcaRepository.class);
        mesaRepository = mock(MesaRepository.class);
        fornecedorRepository = mock(FornecedorRepository.class);

        service = new MarcaServiceImpl();
        service.marcaRepository = marcaRepository;
        service.mesaRepository = mesaRepository;
        service.fornecedorRepository = fornecedorRepository;
    }

    private Marca marca(Long id, String nome, String pais) {
        Marca marca = new Marca();
        marca.setId(id);
        marca.setNome(nome);
        marca.setPaisOrigem(pais);
        return marca;
    }

    // ---------- create ----------

    @Test
    @DisplayName("create: marca com nome novo é persistida e devolvida")
    void create_nomeNovo_persiste() {
        Marca nova = marca(null, "Tramontina", "Brasil");

        assertSame(nova, service.create(nova));
        verify(marcaRepository).persist(nova);
    }

    @Test
    @DisplayName("create: nome já existente lança conflito (409) e não persiste")
    void create_nomeDuplicado_lancaConflito() {
        when(marcaRepository.count("upper(nome) = upper(?1)", "IKEA")).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(marca(null, "IKEA", "Suécia")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Já existe uma marca com este nome", erro.getMessage());
        verify(marcaRepository, never()).persist(any(Marca.class));
    }

    // ---------- update ----------

    @Test
    @DisplayName("update: copia nome e país para a marca persistida")
    void update_atualizaCampos() {
        Marca persistida = marca(1L, "Tramontina", "Brasil");
        when(marcaRepository.findById(1L)).thenReturn(persistida);

        service.update(1L, marca(null, "Tramontina Móveis", "Argentina"));

        assertEquals("Tramontina Móveis", persistida.getNome());
        assertEquals("Argentina", persistida.getPaisOrigem());
    }

    @Test
    @DisplayName("update: marca inexistente lança NotFound (404)")
    void update_inexistente_lancaNotFound() {
        when(marcaRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.update(99L, marca(null, "IKEA", "Suécia")));
    }

    @Test
    @DisplayName("update: nome usado por outra marca lança conflito (409) e não altera a marca")
    void update_nomeDeOutraMarca_lancaConflito() {
        Marca persistida = marca(1L, "Tramontina", "Brasil");
        when(marcaRepository.findById(1L)).thenReturn(persistida);
        when(marcaRepository.count("upper(nome) = upper(?1) and id <> ?2", "IKEA", 1L)).thenReturn(1L);

        assertThrows(BusinessValidationException.class, () -> service.update(1L, marca(null, "IKEA", "Suécia")));

        assertEquals("Tramontina", persistida.getNome());
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete: marca usada por um fornecedor lança conflito (409) e não exclui")
    void delete_marcaDeFornecedor_lancaConflito() {
        when(fornecedorRepository.count("marca.id", 1L)).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        verify(marcaRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete: marca usada por mesas lança conflito (409) e não exclui")
    void delete_marcaDeMesa_lancaConflito() {
        when(mesaRepository.count("marca.id", 1L)).thenReturn(3L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        verify(marcaRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete: marca inexistente lança NotFound (404)")
    void delete_inexistente_lancaNotFound() {
        when(marcaRepository.deleteById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    @Test
    @DisplayName("delete: marca sem vínculo é excluída")
    void delete_semVinculo_exclui() {
        when(marcaRepository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(marcaRepository).deleteById(1L);
    }

    // ---------- consultas ----------

    @Test
    @DisplayName("findById: devolve a marca existente")
    void findById_existente() {
        Marca marca = marca(1L, "Tramontina", "Brasil");
        when(marcaRepository.findById(1L)).thenReturn(marca);

        assertSame(marca, service.findById(1L));
    }

    @Test
    @DisplayName("findById: inexistente lança NotFound (404)")
    void findById_inexistente_lancaNotFound() {
        when(marcaRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("findAll: devolve todas as marcas")
    void findAll_devolveLista() {
        when(marcaRepository.listAll()).thenReturn(List.of(marca(1L, "A1", "BR"), marca(2L, "B2", "SE")));

        assertEquals(2, service.findAll().size());
    }
}
