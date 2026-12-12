package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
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

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Cor;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.model.Material;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Tamanho;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class MesaServiceImplTest {

    private MesaServiceImpl service;
    private MesaRepository mesaRepository;

    private Cor cor;
    private Marca marca;
    private Fornecedor fornecedor;
    private Material material;

    @BeforeEach
    void setUp() {
        mesaRepository = mock(MesaRepository.class);
        service = new MesaServiceImpl();
        service.mesaRepository = mesaRepository;

        cor = new Cor();
        cor.setId(1L);
        marca = new Marca();
        marca.setId(1L);
        fornecedor = new Fornecedor();
        fornecedor.setId(1L);
        material = new Material();
        material.setId(1L);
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

    // ---------- create ----------

    @Test
    @DisplayName("create: mesa com modelo novo é persistida e devolvida")
    void create_modeloNovo_persiste() {
        Mesa nova = mesa(null, "Treliça");

        assertSame(nova, service.create(nova));
        verify(mesaRepository).persist(nova);
    }

    @Test
    @DisplayName("create: mesa com o mesmo modelo lança conflito (409) e não persiste")
    void create_modeloDuplicado_lancaConflito() {
        when(mesaRepository.count("upper(modelo) = upper(?1)", "Treliça")).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(mesa(null, "Treliça")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Já existe uma mesa com este modelo", erro.getMessage());
        verify(mesaRepository, never()).persist(any(Mesa.class));
    }

    // ---------- update ----------

    @Test
    @DisplayName("update: copia todos os campos para a mesa persistida")
    void update_copiaTodosOsCampos() {
        Mesa persistida = new Mesa();
        persistida.setId(1L);
        persistida.setModelo("Antiga");
        when(mesaRepository.findById(1L)).thenReturn(persistida);

        Mesa nova = mesa(null, "Ripada");
        service.update(1L, nova);

        assertEquals("Ripada", persistida.getModelo());
        assertEquals("Mesa de jantar com estrutura em metalon", persistida.getDescricao());
        assertEquals(10, persistida.getEstoque().intValue());
        assertEquals(new BigDecimal("1899.90"), persistida.getPreco());
        assertEquals(Tamanho.GRANDE, persistida.getTamanho());
        assertSame(cor, persistida.getCor());
        assertSame(marca, persistida.getMarca());
        assertSame(fornecedor, persistida.getFornecedor());
        assertEquals(1, persistida.getMateriais().size());
    }

    @Test
    @DisplayName("update: mesa inexistente lança NotFound (404)")
    void update_inexistente_lancaNotFound() {
        when(mesaRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.update(99L, mesa(null, "Ripada")));
    }

    @Test
    @DisplayName("update: modelo já usado por outra mesa lança conflito (409) e não altera")
    void update_modeloDeOutraMesa_lancaConflito() {
        Mesa persistida = mesa(1L, "Treliça");
        when(mesaRepository.findById(1L)).thenReturn(persistida);
        when(mesaRepository.count("upper(modelo) = upper(?1) and id <> ?2", "Ripada", 1L)).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.update(1L, mesa(null, "Ripada")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Treliça", persistida.getModelo());
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete: mesa existente é excluída")
    void delete_existente_exclui() {
        when(mesaRepository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(mesaRepository).removerDasListasDeDesejo(1L);
        verify(mesaRepository).deleteById(1L);
    }

    @Test
    @DisplayName("delete: mesa inexistente lança NotFound (404)")
    void delete_inexistente_lancaNotFound() {
        when(mesaRepository.deleteById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    @Test
    @DisplayName("delete: mesa que já aparece em pedidos lança conflito (409) e não é excluída")
    void delete_comPedidos_lancaConflito() {
        when(mesaRepository.possuiPedidos(1L)).thenReturn(true);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        verify(mesaRepository, never()).deleteById(1L);
    }

    // ---------- consultas ----------

    @Test
    @DisplayName("findById: devolve a mesa existente")
    void findById_existente() {
        Mesa mesa = mesa(1L, "Treliça");
        when(mesaRepository.findById(1L)).thenReturn(mesa);

        assertSame(mesa, service.findById(1L));
    }

    @Test
    @DisplayName("findById: inexistente lança NotFound (404), e não devolve null")
    void findById_inexistente_lancaNotFound() {
        when(mesaRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("findAll: devolve todas as mesas")
    void findAll_devolveLista() {
        when(mesaRepository.listAll()).thenReturn(List.of(mesa(1L, "Treliça"), mesa(2L, "Ripada")));

        assertEquals(2, service.findAll().size());
    }

    @Test
    @DisplayName("findByModelo: delega ao repositório")
    void findByModelo_delega() {
        when(mesaRepository.findByModelo("Trel")).thenReturn(List.of(mesa(1L, "Treliça")));

        assertEquals(1, service.findByModelo("Trel").size());
        verify(mesaRepository).findByModelo("Trel");
    }

    @Test
    @DisplayName("findByMaterial: delega ao repositório")
    void findByMaterial_delega() {
        when(mesaRepository.findByMaterial("Metalon")).thenReturn(List.of(mesa(1L, "Treliça")));

        assertEquals(1, service.findByMaterial("Metalon").size());
        verify(mesaRepository).findByMaterial("Metalon");
    }
}
