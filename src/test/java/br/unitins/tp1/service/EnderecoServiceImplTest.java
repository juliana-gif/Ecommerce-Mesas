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
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.repository.EnderecoRepository;
import jakarta.ws.rs.NotFoundException;

class EnderecoServiceImplTest {

    private EnderecoServiceImpl service;
    private EnderecoRepository enderecoRepository;

    @BeforeEach
    void setUp() {
        enderecoRepository = mock(EnderecoRepository.class);
        service = new EnderecoServiceImpl();
        service.enderecoRepository = enderecoRepository;
    }

    private Endereco endereco(Long id, String cidade) {
        Endereco endereco = new Endereco();
        endereco.setId(id);
        endereco.setLogradouro("Rua NE 5");
        endereco.setNumero("12");
        endereco.setBairro("Plano Diretor Norte");
        endereco.setCidade(cidade);
        endereco.setEstado("TO");
        endereco.setCep("77006020");
        return endereco;
    }

    @Test
    @DisplayName("findByPessoa: delega ao repository com o id da pessoa")
    void findByPessoa_delega() {
        List<Endereco> lista = List.of(endereco(1L, "Palmas"));
        when(enderecoRepository.findByPessoa(4L)).thenReturn(lista);

        assertSame(lista, service.findByPessoa(4L));
    }

    @Test
    @DisplayName("findById: endereço da própria pessoa é devolvido")
    void findById_proprio_devolve() {
        Endereco endereco = endereco(1L, "Palmas");
        when(enderecoRepository.findByIdAndPessoa(1L, 4L)).thenReturn(Optional.of(endereco));

        assertSame(endereco, service.findById(1L, 4L));
    }

    @Test
    @DisplayName("findById: endereço de outra pessoa ou inexistente lança NotFound (404)")
    void findById_deOutraPessoa_lancaNotFound() {
        when(enderecoRepository.findByIdAndPessoa(1L, 99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.findById(1L, 99L));
    }

    @Test
    @DisplayName("create: persiste o endereço")
    void create_persiste() {
        Endereco endereco = endereco(null, "Palmas");

        assertSame(endereco, service.create(endereco));
        verify(enderecoRepository).persist(endereco);
    }

    @Test
    @DisplayName("update: copia todos os campos para o endereço persistido")
    void update_copiaCampos() {
        Endereco persistido = endereco(1L, "Palmas");
        when(enderecoRepository.findByIdAndPessoa(1L, 4L)).thenReturn(Optional.of(persistido));

        Endereco novo = endereco(null, "Gurupi");
        novo.setComplemento("Casa 2");
        novo.setCep("77400000");
        service.update(1L, 4L, novo);

        assertEquals("Gurupi", persistido.getCidade());
        assertEquals("Casa 2", persistido.getComplemento());
        assertEquals("77400000", persistido.getCep());
    }

    @Test
    @DisplayName("update: endereço de outra pessoa lança NotFound (404)")
    void update_deOutraPessoa_lancaNotFound() {
        when(enderecoRepository.findByIdAndPessoa(1L, 99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.update(1L, 99L, endereco(null, "Gurupi")));
    }

    @Test
    @DisplayName("delete: remove o endereço da própria pessoa")
    void delete_proprio_remove() {
        Endereco endereco = endereco(1L, "Palmas");
        when(enderecoRepository.findByIdAndPessoa(1L, 4L)).thenReturn(Optional.of(endereco));

        service.delete(1L, 4L);

        verify(enderecoRepository).delete(endereco);
    }

    @Test
    @DisplayName("delete: endereço de outra pessoa lança NotFound e não remove nada")
    void delete_deOutraPessoa_naoRemove() {
        when(enderecoRepository.findByIdAndPessoa(1L, 99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.delete(1L, 99L));
        verify(enderecoRepository, never()).delete(any(Endereco.class));
    }
}
