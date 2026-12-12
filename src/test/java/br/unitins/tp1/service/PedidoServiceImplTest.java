package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.CriarPedidoDTO;
import br.unitins.tp1.dto.ItemPedidoDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.FormaPagamento;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.PedidoRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class PedidoServiceImplTest {

    private PedidoServiceImpl service;
    private PedidoRepository repository;
    private MesaService mesaService;
    private EnderecoService enderecoService;

    private Usuario comprador;
    private Mesa trelica;
    private Mesa ripada;

    @BeforeEach
    void setUp() {
        repository = mock(PedidoRepository.class);
        mesaService = mock(MesaService.class);
        enderecoService = mock(EnderecoService.class);

        service = new PedidoServiceImpl();
        service.repository = repository;
        service.mesaService = mesaService;
        service.enderecoService = enderecoService;

        Cliente cliente = new Cliente();
        cliente.setId(4L);
        comprador = new Usuario();
        comprador.setId(2L);
        comprador.setLogin("maria@email.com");
        comprador.setPessoa(cliente);

        trelica = mesa(1L, "Treliça", "1899.90", 10);
        ripada = mesa(2L, "Ripada", "649.90", 1);
        when(mesaService.findById(1L)).thenReturn(trelica);
        when(mesaService.findById(2L)).thenReturn(ripada);

        Endereco endereco = new Endereco();
        endereco.setLogradouro("Rua NE 5");
        endereco.setNumero("12");
        endereco.setBairro("Plano Diretor Norte");
        endereco.setCidade("Palmas");
        endereco.setEstado("TO");
        endereco.setCep("77006020");
        when(enderecoService.findById(7L, 4L)).thenReturn(endereco);
    }

    private Mesa mesa(Long id, String modelo, String preco, int estoque) {
        Mesa mesa = new Mesa();
        mesa.setId(id);
        mesa.setModelo(modelo);
        mesa.setPreco(new BigDecimal(preco));
        mesa.setEstoque(estoque);
        return mesa;
    }

    private CriarPedidoDTO dto(ItemPedidoDTO... itens) {
        return new CriarPedidoDTO(List.of(itens), 7L, FormaPagamento.PIX);
    }

    // ---------- criar ----------

    @Test
    @DisplayName("criar: calcula total, baixa estoque, cria pagamento PENDENTE e grava o endereço em texto")
    void criar_valido_montaPedido() {
        Pedido pedido = service.criar(comprador, dto(new ItemPedidoDTO(1L, 2), new ItemPedidoDTO(2L, 1)));

        assertEquals(new BigDecimal("4449.70"), pedido.getValorTotal()); // 2 x 1899.90 + 649.90
        assertEquals(StatusPedido.ABERTO, pedido.getStatus());
        assertEquals(2, pedido.getItens().size());
        assertEquals(8, trelica.getEstoque().intValue());
        assertEquals(0, ripada.getEstoque().intValue());
        assertEquals(StatusPagamento.PENDENTE, pedido.getPagamento().getStatus());
        assertEquals(new BigDecimal("4449.70"), pedido.getPagamento().getValor());
        assertSame(pedido, pedido.getPagamento().getPedido());
        assertEquals("Rua NE 5, 12 - Plano Diretor Norte, Palmas/TO - CEP 77006020", pedido.getEnderecoEntrega());
        assertTrue(pedido.getNumero().startsWith("PED-"));
        verify(repository).persist(pedido);
    }

    @Test
    @DisplayName("criar: guarda o preço da mesa no item (valorUnitario)")
    void criar_guardaPrecoNoItem() {
        Pedido pedido = service.criar(comprador, dto(new ItemPedidoDTO(1L, 1)));

        ItemPedido item = pedido.getItens().get(0);
        assertEquals(new BigDecimal("1899.90"), item.getValorUnitario());
        trelica.setPreco(new BigDecimal("2500.00"));
        assertEquals(new BigDecimal("1899.90"), item.getValorUnitario());
    }

    @Test
    @DisplayName("criar: estoque insuficiente lança conflito (409) e não grava o pedido")
    void criar_estoqueInsuficiente_lancaConflito() {
        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.criar(comprador, dto(new ItemPedidoDTO(2L, 2))));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Estoque insuficiente para a mesa Ripada (disponível: 1)", erro.getMessage());
        verify(repository, never()).persist(any(Pedido.class));
    }

    @Test
    @DisplayName("criar: mesma mesa duas vezes no pedido lança 400")
    void criar_mesaRepetida_lanca400() {
        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.criar(comprador, dto(new ItemPedidoDTO(1L, 1), new ItemPedidoDTO(1L, 1))));

        assertEquals(Response.Status.BAD_REQUEST, erro.getStatus());
    }

    @Test
    @DisplayName("criar: endereço de outro cliente propaga NotFound (404)")
    void criar_enderecoDeOutroCliente_propagaNotFound() {
        when(enderecoService.findById(7L, 4L)).thenThrow(new NotFoundException("Endereço não encontrado"));

        assertThrows(NotFoundException.class, () -> service.criar(comprador, dto(new ItemPedidoDTO(1L, 1))));
        assertEquals(10, trelica.getEstoque().intValue());
    }

    @Test
    @DisplayName("criar: mesa inexistente propaga NotFound (404)")
    void criar_mesaInexistente_propagaNotFound() {
        when(mesaService.findById(99L)).thenThrow(new NotFoundException("Mesa não encontrada"));

        assertThrows(NotFoundException.class, () -> service.criar(comprador, dto(new ItemPedidoDTO(99L, 1))));
    }

    // ---------- buscarVisivel / listar ----------

    private Pedido pedidoAberto(Long id, Long compradorId) {
        Usuario dono = new Usuario();
        dono.setId(compradorId);
        Pedido pedido = new Pedido();
        pedido.setId(id);
        pedido.setStatus(StatusPedido.ABERTO);
        pedido.setComprador(dono);
        ItemPedido item = new ItemPedido();
        item.setMesa(trelica);
        item.setQuantidade(3);
        item.setValorUnitario(trelica.getPreco());
        pedido.adicionarItem(item);
        return pedido;
    }

    @Test
    @DisplayName("buscarVisivel: cliente vê o próprio pedido")
    void buscarVisivel_proprio() {
        Pedido pedido = pedidoAberto(1L, 2L);
        when(repository.findByIdComDetalhes(1L)).thenReturn(pedido);

        assertSame(pedido, service.buscarVisivel(1L, 2L, false));
    }

    @Test
    @DisplayName("buscarVisivel: pedido de outro cliente responde 404")
    void buscarVisivel_deOutro_lancaNotFound() {
        when(repository.findByIdComDetalhes(1L)).thenReturn(pedidoAberto(1L, 9L));

        assertThrows(NotFoundException.class, () -> service.buscarVisivel(1L, 2L, false));
    }

    @Test
    @DisplayName("buscarVisivel: administrador vê pedido de qualquer cliente")
    void buscarVisivel_admin_veTodos() {
        Pedido pedido = pedidoAberto(1L, 9L);
        when(repository.findByIdComDetalhes(1L)).thenReturn(pedido);

        assertSame(pedido, service.buscarVisivel(1L, 1L, true));
    }

    @Test
    @DisplayName("buscarVisivel: pedido inexistente lança NotFound (404)")
    void buscarVisivel_inexistente() {
        when(repository.findByIdComDetalhes(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.buscarVisivel(99L, 2L, true));
    }

    @Test
    @DisplayName("listarTodos: sem status lista tudo, com status filtra")
    void listarTodos_filtraPorStatus() {
        service.listarTodos(null);
        verify(repository).findAllComDetalhes();

        service.listarTodos(StatusPedido.PAGO);
        verify(repository).findByStatus(StatusPedido.PAGO);
    }

    // ---------- cancelar ----------

    @Test
    @DisplayName("cancelar: pedido aberto vira CANCELADO e devolve o estoque")
    void cancelar_aberto_devolveEstoque() {
        Pedido pedido = pedidoAberto(1L, 2L);
        when(repository.findByIdComDetalhes(1L)).thenReturn(pedido);

        service.cancelar(1L, 2L, false);

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
        assertEquals(13, trelica.getEstoque().intValue());
    }

    @Test
    @DisplayName("cancelar: pedido já pago lança conflito (409) e não mexe no estoque")
    void cancelar_pago_lancaConflito() {
        Pedido pedido = pedidoAberto(1L, 2L);
        pedido.setStatus(StatusPedido.PAGO);
        when(repository.findByIdComDetalhes(1L)).thenReturn(pedido);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.cancelar(1L, 2L, false));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals(10, trelica.getEstoque().intValue());
    }
}
