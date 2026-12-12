package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.MesaVitrineResponseDTO;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Cor;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Tamanho;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.ListaDesejoService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class ListaDesejoResourceTest {

    private ListaDesejoResource resource;
    private ListaDesejoService service;
    private UsuarioAutenticadoService usuarioAutenticadoService;

    @BeforeEach
    void setUp() {
        service = mock(ListaDesejoService.class);
        usuarioAutenticadoService = mock(UsuarioAutenticadoService.class);

        resource = new ListaDesejoResource();
        resource.service = service;
        resource.usuarioAutenticadoService = usuarioAutenticadoService;

        // cliente logado: pessoa/cliente id 4
        Cliente cliente = new Cliente();
        cliente.setId(4L);
        Usuario usuario = new Usuario();
        usuario.setId(2L);
        usuario.setPessoa(cliente);
        when(usuarioAutenticadoService.obter()).thenReturn(usuario);
    }

    private Mesa mesa(Long id) {
        Cor cor = new Cor();
        cor.setNome("Preto");
        Marca marca = new Marca();
        marca.setNome("Etna");

        Mesa mesa = new Mesa();
        mesa.setId(id);
        mesa.setModelo("Treliça");
        mesa.setPreco(new BigDecimal("1899.90"));
        mesa.setEstoque(10);
        mesa.setTamanho(Tamanho.GRANDE);
        mesa.setCor(cor);
        mesa.setMarca(marca);
        return mesa;
    }

    @Test
    @DisplayName("listar: retorna 200 com as mesas no DTO da vitrine")
    void listar_retorna200() {
        when(service.listar(4L)).thenReturn(List.of(mesa(1L)));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        List<?> corpo = (List<?>) response.getEntity();
        MesaVitrineResponseDTO dto = assertInstanceOf(MesaVitrineResponseDTO.class, corpo.get(0));
        assertEquals("Treliça", dto.modelo());
    }

    @Test
    @DisplayName("adicionar: retorna 204 e usa o cliente do token")
    void adicionar_retorna204() {
        Response response = resource.adicionar(1L);

        assertEquals(204, response.getStatus());
        verify(service).adicionar(4L, 1L);
    }

    @Test
    @DisplayName("adicionar: mesa inexistente propaga NotFound (404)")
    void adicionar_mesaInexistente_propagaNotFound() {
        doThrow(new NotFoundException("Mesa não encontrada")).when(service).adicionar(4L, 99L);

        assertThrows(NotFoundException.class, () -> resource.adicionar(99L));
    }

    @Test
    @DisplayName("remover: retorna 204 e usa o cliente do token")
    void remover_retorna204() {
        Response response = resource.remover(1L);

        assertEquals(204, response.getStatus());
        verify(service).remover(4L, 1L);
    }

    @Test
    @DisplayName("remover: mesa fora da lista propaga NotFound (404)")
    void remover_foraDaLista_propagaNotFound() {
        doThrow(new NotFoundException("Mesa não está na lista de desejos")).when(service).remover(4L, 5L);

        assertThrows(NotFoundException.class, () -> resource.remover(5L));
    }
}
