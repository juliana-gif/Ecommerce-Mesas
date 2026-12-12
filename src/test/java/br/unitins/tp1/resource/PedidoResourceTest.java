package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.CriarPedidoDTO;
import br.unitins.tp1.dto.ItemPedidoDTO;
import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.FormaPagamento;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Pagamento;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.PagamentoService;
import br.unitins.tp1.service.PedidoService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class PedidoResourceTest {

    private PedidoResource resource;
    private PedidoService pedidoService;
    private PagamentoService pagamentoService;
    private UsuarioAutenticadoService usuarioAutenticadoService;
    private SecurityIdentity identity;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        pedidoService = mock(PedidoService.class);
        pagamentoService = mock(PagamentoService.class);
        usuarioAutenticadoService = mock(UsuarioAutenticadoService.class);
        identity = mock(SecurityIdentity.class);

        resource = new PedidoResource();
        resource.pedidoService = pedidoService;
        resource.pagamentoService = pagamentoService;
        resource.usuarioAutenticadoService = usuarioAutenticadoService;
        resource.identity = identity;

        usuario = new Usuario();
        usuario.setId(2L);
        usuario.setLogin("maria@email.com");
        when(usuarioAutenticadoService.obter()).thenReturn(usuario);
    }

    private Pedido pedido(Long id) {
        Mesa mesa = new Mesa();
        mesa.setId(1L);
        mesa.setModelo("Treliça");

        Pedido pedido = new Pedido();
        pedido.setId(id);
        pedido.setNumero("PED-ABC");
        pedido.setStatus(StatusPedido.ABERTO);
        pedido.setValorTotal(new BigDecimal("1899.90"));
        pedido.setComprador(usuario);
        ItemPedido item = new ItemPedido();
        item.setMesa(mesa);
        item.setQuantidade(1);
        item.setValorUnitario(new BigDecimal("1899.90"));
        pedido.adicionarItem(item);
        Pagamento pagamento = new Pagamento();
        pagamento.setStatus(StatusPagamento.PENDENTE);
        pagamento.setForma(FormaPagamento.PIX);
        pedido.setPagamento(pagamento);
        return pedido;
    }

    @Test
    @DisplayName("comprar: retorna 201 com o pedido do usuário do token")
    void comprar_retorna201() {
        CriarPedidoDTO dto = new CriarPedidoDTO(List.of(new ItemPedidoDTO(1L, 1)), 1L, FormaPagamento.PIX);
        when(pedidoService.criar(usuario, dto)).thenReturn(pedido(10L));

        Response response = resource.comprar(dto);

        assertEquals(201, response.getStatus());
        PedidoResponseDTO corpo = assertInstanceOf(PedidoResponseDTO.class, response.getEntity());
        assertEquals("PED-ABC", corpo.numero());
        assertEquals(new BigDecimal("1899.90"), corpo.itens().get(0).subtotal());
        assertEquals(StatusPagamento.PENDENTE, corpo.pagamento().status());
    }

    @Test
    @DisplayName("comprar: estoque insuficiente propaga 409")
    void comprar_semEstoque_propaga409() {
        CriarPedidoDTO dto = new CriarPedidoDTO(List.of(new ItemPedidoDTO(1L, 50)), 1L, FormaPagamento.PIX);
        when(pedidoService.criar(usuario, dto))
                .thenThrow(new BusinessValidationException(Response.Status.CONFLICT, "Estoque insuficiente"));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class, () -> resource.comprar(dto));
        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("historico: lista os pedidos do usuário do token")
    void historico_usaUsuarioDoToken() {
        when(pedidoService.listarDoComprador(2L)).thenReturn(List.of(pedido(1L), pedido(2L)));

        Response response = resource.historico();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscar: cliente (sem ADM) busca só como dono")
    void buscar_cliente_naoGerencia() {
        when(identity.hasRole("ADM")).thenReturn(false);
        when(pedidoService.buscarVisivel(1L, 2L, false)).thenReturn(pedido(1L));

        assertEquals(200, resource.buscar(1L).getStatus());
        verify(pedidoService).buscarVisivel(1L, 2L, false);
    }

    @Test
    @DisplayName("buscar: pedido de outro cliente propaga 404")
    void buscar_deOutro_propaga404() {
        when(pedidoService.buscarVisivel(9L, 2L, false)).thenThrow(new NotFoundException("Pedido não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.buscar(9L));
    }

    @Test
    @DisplayName("cancelar: administrador cancela como gerente")
    void cancelar_admin() {
        when(identity.hasRole("ADM")).thenReturn(true);
        Pedido cancelado = pedido(1L);
        cancelado.setStatus(StatusPedido.CANCELADO);
        when(pedidoService.cancelar(1L, 2L, true)).thenReturn(cancelado);

        PedidoResponseDTO corpo = (PedidoResponseDTO) resource.cancelar(1L).getEntity();

        assertEquals(StatusPedido.CANCELADO, corpo.status());
    }

    @Test
    @DisplayName("listar: repassa o filtro de status")
    void listar_comStatus() {
        when(pedidoService.listarTodos(StatusPedido.ABERTO)).thenReturn(List.of(pedido(1L)));

        assertEquals(1, ((List<?>) resource.listar(StatusPedido.ABERTO).getEntity()).size());
    }

    @Test
    @DisplayName("aprovar e recusar pagamento: delegam ao PagamentoService")
    void aprovarERecusar() {
        when(pagamentoService.aprovar(1L)).thenReturn(pedido(1L));
        when(pagamentoService.recusar(2L)).thenReturn(pedido(2L));

        assertEquals(200, resource.aprovarPagamento(1L).getStatus());
        assertEquals(200, resource.recusarPagamento(2L).getStatus());
        verify(pagamentoService).aprovar(1L);
        verify(pagamentoService).recusar(2L);
    }
}
