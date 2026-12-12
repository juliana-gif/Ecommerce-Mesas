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
import br.unitins.tp1.model.Cor;
import br.unitins.tp1.repository.CorRepository;
import br.unitins.tp1.repository.MesaRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class CorServiceImplTest {

    private CorServiceImpl service;
    private CorRepository corRepository;
    private MesaRepository mesaRepository;

    @BeforeEach
    void setUp() {
        corRepository = mock(CorRepository.class);
        mesaRepository = mock(MesaRepository.class);

        service = new CorServiceImpl();
        service.corRepository = corRepository;
        service.mesaRepository = mesaRepository;
    }

    private Cor cor(Long id, String nome, String hex) {
        Cor cor = new Cor();
        cor.setId(id);
        cor.setNome(nome);
        cor.setCodigoHexadecimal(hex);
        return cor;
    }

    // ---------- create ----------

    @Test
    @DisplayName("create: cor com nome novo é persistida e devolvida")
    void create_nomeNovo_persiste() {
        Cor nova = cor(null, "Preto", "#000000");

        Cor criada = service.create(nova);

        assertSame(nova, criada);
        verify(corRepository).persist(nova);
    }

    @Test
    @DisplayName("create: nome já existente lança conflito (409) e não persiste")
    void create_nomeDuplicado_lancaConflito() {
        when(corRepository.count("upper(nome) = upper(?1)", "Preto")).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(cor(null, "Preto", "#000000")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Já existe uma cor com este nome", erro.getMessage());
        verify(corRepository, never()).persist(any(Cor.class));
    }

    // ---------- update ----------

    @Test
    @DisplayName("update: copia nome e código hexadecimal para a cor persistida")
    void update_atualizaCampos() {
        Cor persistida = cor(1L, "Preto", "#000000");
        when(corRepository.findById(1L)).thenReturn(persistida);

        service.update(1L, cor(null, "Grafite", "#333333"));

        assertEquals("Grafite", persistida.getNome());
        assertEquals("#333333", persistida.getCodigoHexadecimal());
    }

    @Test
    @DisplayName("update: cor inexistente lança NotFound (404)")
    void update_inexistente_lancaNotFound() {
        when(corRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.update(99L, cor(null, "Grafite", "#333333")));
    }

    @Test
    @DisplayName("update: nome já usado por outra cor lança conflito (409) e não altera a cor")
    void update_nomeDeOutraCor_lancaConflito() {
        Cor persistida = cor(1L, "Preto", "#000000");
        when(corRepository.findById(1L)).thenReturn(persistida);
        when(corRepository.count("upper(nome) = upper(?1) and id <> ?2", "Branco", 1L)).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.update(1L, cor(null, "Branco", "#FFFFFF")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Preto", persistida.getNome());
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete: cor usada por mesas lança conflito (409) e não exclui")
    void delete_corEmUso_lancaConflito() {
        when(mesaRepository.count("cor.id", 1L)).thenReturn(2L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        verify(corRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete: cor inexistente lança NotFound (404)")
    void delete_inexistente_lancaNotFound() {
        when(corRepository.deleteById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    @Test
    @DisplayName("delete: cor sem vínculo é excluída")
    void delete_semVinculo_exclui() {
        when(corRepository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(corRepository).deleteById(1L);
    }

    // ---------- consultas ----------

    @Test
    @DisplayName("findById: devolve a cor existente")
    void findById_existente() {
        Cor cor = cor(1L, "Preto", "#000000");
        when(corRepository.findById(1L)).thenReturn(cor);

        assertSame(cor, service.findById(1L));
    }

    @Test
    @DisplayName("findById: inexistente lança NotFound (404)")
    void findById_inexistente_lancaNotFound() {
        when(corRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("findAll: devolve todas as cores")
    void findAll_devolveLista() {
        when(corRepository.listAll()).thenReturn(List.of(cor(1L, "Preto", "#000000"), cor(2L, "Branco", "#FFFFFF")));

        assertEquals(2, service.findAll().size());
    }
}
