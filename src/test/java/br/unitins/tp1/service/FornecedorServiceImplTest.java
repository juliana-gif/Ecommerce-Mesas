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
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.repository.FornecedorRepository;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class FornecedorServiceImplTest {

    private FornecedorServiceImpl service;
    private FornecedorRepository fornecedorRepository;
    private MesaRepository mesaRepository;

    private Marca marca1;
    private Marca marca2;

    @BeforeEach
    void setUp() {
        fornecedorRepository = mock(FornecedorRepository.class);
        mesaRepository = mock(MesaRepository.class);

        service = new FornecedorServiceImpl();
        service.fornecedorRepository = fornecedorRepository;
        service.mesaRepository = mesaRepository;

        marca1 = new Marca();
        marca1.setId(1L);
        marca2 = new Marca();
        marca2.setId(2L);
    }

    private Fornecedor fornecedor(Long id, String nome, String cnpj, Marca marca) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(id);
        fornecedor.setNome(nome);
        fornecedor.setCnpj(cnpj);
        fornecedor.setTelefone("11999990001");
        fornecedor.setEmail("contato@empresa.com");
        fornecedor.setMarca(marca);
        return fornecedor;
    }

    // ---------- create ----------

    @Test
    @DisplayName("create: fornecedor com marca e CNPJ livres é persistido e devolvido")
    void create_dadosLivres_persiste() {
        Fornecedor novo = fornecedor(null, "Móveis Brasil", "12345678000190", marca1);

        assertSame(novo, service.create(novo));
        verify(fornecedorRepository).persist(novo);
    }

    @Test
    @DisplayName("create: marca já vinculada a outro fornecedor lança conflito (409) e não persiste")
    void create_marcaJaVinculada_lancaConflito() {
        when(fornecedorRepository.count("marca.id", 1L)).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(fornecedor(null, "Móveis Brasil", "12345678000190", marca1)));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Marca já vinculada a outro fornecedor", erro.getMessage());
        verify(fornecedorRepository, never()).persist(any(Fornecedor.class));
    }

    @Test
    @DisplayName("create: CNPJ já cadastrado lança conflito (409) e não persiste")
    void create_cnpjDuplicado_lancaConflito() {
        when(fornecedorRepository.count("cnpj", "12345678000190")).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(fornecedor(null, "Móveis Brasil", "12345678000190", marca1)));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Já existe um fornecedor com este CNPJ", erro.getMessage());
        verify(fornecedorRepository, never()).persist(any(Fornecedor.class));
    }

    // ---------- update ----------

    @Test
    @DisplayName("update: copia todos os campos e permite manter a própria marca e o próprio CNPJ")
    void update_atualizaCampos() {
        Fornecedor persistido = fornecedor(5L, "Antigo", "11111111000111", marca1);
        when(fornecedorRepository.findById(5L)).thenReturn(persistido);

        service.update(5L, fornecedor(null, "Novo Nome", "22222222000122", marca1));

        assertEquals("Novo Nome", persistido.getNome());
        assertEquals("22222222000122", persistido.getCnpj());
        assertSame(marca1, persistido.getMarca());
    }

    @Test
    @DisplayName("update: fornecedor inexistente lança NotFound (404)")
    void update_inexistente_lancaNotFound() {
        when(fornecedorRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class,
                () -> service.update(99L, fornecedor(null, "Novo", "22222222000122", marca1)));
    }

    @Test
    @DisplayName("update: marca de outro fornecedor lança conflito (409) e não altera")
    void update_marcaDeOutroFornecedor_lancaConflito() {
        Fornecedor persistido = fornecedor(5L, "Antigo", "11111111000111", marca1);
        when(fornecedorRepository.findById(5L)).thenReturn(persistido);
        when(fornecedorRepository.count("marca.id = ?1 and id <> ?2", 2L, 5L)).thenReturn(1L);

        assertThrows(BusinessValidationException.class,
                () -> service.update(5L, fornecedor(null, "Novo", "22222222000122", marca2)));

        assertSame(marca1, persistido.getMarca());
        assertEquals("Antigo", persistido.getNome());
    }

    @Test
    @DisplayName("update: CNPJ de outro fornecedor lança conflito (409) e não altera")
    void update_cnpjDeOutroFornecedor_lancaConflito() {
        Fornecedor persistido = fornecedor(5L, "Antigo", "11111111000111", marca1);
        when(fornecedorRepository.findById(5L)).thenReturn(persistido);
        when(fornecedorRepository.count("cnpj = ?1 and id <> ?2", "22222222000122", 5L)).thenReturn(1L);

        assertThrows(BusinessValidationException.class,
                () -> service.update(5L, fornecedor(null, "Novo", "22222222000122", marca1)));

        assertEquals("11111111000111", persistido.getCnpj());
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete: fornecedor com mesas lança conflito (409) e não exclui")
    void delete_comMesas_lancaConflito() {
        when(mesaRepository.count("fornecedor.id", 1L)).thenReturn(2L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        verify(fornecedorRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete: fornecedor inexistente lança NotFound (404)")
    void delete_inexistente_lancaNotFound() {
        when(fornecedorRepository.deleteById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    @Test
    @DisplayName("delete: fornecedor sem mesas é excluído")
    void delete_semMesas_exclui() {
        when(fornecedorRepository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(fornecedorRepository).deleteById(1L);
    }

    // ---------- consultas ----------

    @Test
    @DisplayName("findById: devolve o fornecedor existente")
    void findById_existente() {
        Fornecedor fornecedor = fornecedor(1L, "Móveis Brasil", "12345678000190", marca1);
        when(fornecedorRepository.findById(1L)).thenReturn(fornecedor);

        assertSame(fornecedor, service.findById(1L));
    }

    @Test
    @DisplayName("findById: inexistente lança NotFound (404)")
    void findById_inexistente_lancaNotFound() {
        when(fornecedorRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("findAll: devolve todos os fornecedores")
    void findAll_devolveLista() {
        when(fornecedorRepository.listAll()).thenReturn(List.of(
                fornecedor(1L, "A", "12345678000190", marca1), fornecedor(2L, "B", "98765432000110", marca2)));

        assertEquals(2, service.findAll().size());
    }
}
