package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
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

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.EnderecoService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class EnderecoResourceTest {

    private EnderecoResource resource;
    private EnderecoService service;
    private UsuarioAutenticadoService usuarioAutenticadoService;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        service = mock(EnderecoService.class);
        usuarioAutenticadoService = mock(UsuarioAutenticadoService.class);

        resource = new EnderecoResource();
        resource.service = service;
        resource.usuarioAutenticadoService = usuarioAutenticadoService;

        // cliente logado: pessoa id 4
        cliente = new Cliente();
        cliente.setId(4L);
        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setPessoa(cliente);
        when(usuarioAutenticadoService.obter()).thenReturn(usuario);
    }

    private EnderecoDTO dto() {
        return new EnderecoDTO("Rua NE 5", "12", "Apto 302", "Plano Diretor Norte", "Palmas", "TO", "77006020");
    }

    private Endereco endereco(Long id) {
        Endereco endereco = EnderecoResource.montar(dto());
        endereco.setId(id);
        endereco.setPessoa(cliente);
        return endereco;
    }

    @Test
    @DisplayName("listarMeusEnderecos: busca pelos endereços da pessoa do token")
    void listar_usaPessoaDoToken() {
        when(service.findByPessoa(4L)).thenReturn(List.of(endereco(1L), endereco(2L)));

        Response response = resource.listarMeusEnderecos();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
        verify(service).findByPessoa(4L);
    }

    @Test
    @DisplayName("buscarPorId: retorna 200 com o endereço da pessoa do token")
    void buscarPorId_retorna200() {
        when(service.findById(1L, 4L)).thenReturn(endereco(1L));

        Response response = resource.buscarPorId(1L);

        EnderecoResponseDTO corpo = assertInstanceOf(EnderecoResponseDTO.class, response.getEntity());
        assertEquals("Palmas", corpo.cidade());
    }

    @Test
    @DisplayName("buscarPorId: endereço de outro cliente propaga NotFound (404)")
    void buscarPorId_deOutroCliente_propagaNotFound() {
        when(service.findById(9L, 4L)).thenThrow(new NotFoundException("Endereço não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(9L));
    }

    @Test
    @DisplayName("inserir: retorna 201 e liga o endereço à pessoa do token")
    void inserir_retorna201ELigaPessoa() {
        when(service.create(any(Endereco.class))).thenAnswer(invocation -> {
            Endereco criado = invocation.getArgument(0);
            criado.setId(5L);
            return criado;
        });

        Response response = resource.inserir(dto());

        assertEquals(201, response.getStatus());
        ArgumentCaptor<Endereco> captor = ArgumentCaptor.forClass(Endereco.class);
        verify(service).create(captor.capture());
        assertSame(cliente, captor.getValue().getPessoa());
        assertEquals("TO", captor.getValue().getEstado());
    }

    @Test
    @DisplayName("atualizar: retorna 204 e passa id da URL e pessoa do token")
    void atualizar_retorna204() {
        Response response = resource.atualizar(1L, dto());

        assertEquals(204, response.getStatus());
        verify(service).update(eq(1L), eq(4L), any(Endereco.class));
    }

    @Test
    @DisplayName("excluir: retorna 204 e passa id da URL e pessoa do token")
    void excluir_retorna204() {
        Response response = resource.excluir(1L);

        assertEquals(204, response.getStatus());
        verify(service).delete(1L, 4L);
    }

    @Test
    @DisplayName("excluir: endereço de outro cliente propaga NotFound (404)")
    void excluir_deOutroCliente_propagaNotFound() {
        doThrow(new NotFoundException("Endereço não encontrado")).when(service).delete(9L, 4L);

        assertThrows(NotFoundException.class, () -> resource.excluir(9L));
    }
}
