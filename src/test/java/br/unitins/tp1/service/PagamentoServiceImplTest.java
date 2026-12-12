package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.FormaPagamento;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Pagamento;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.repository.PedidoRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class PagamentoServiceImplTest {

    private PagamentoServiceImpl service;
    private PedidoRepository pedidoRepository;
    private Pedido pedido;
    private Mesa mesa;

    @BeforeEach
    void setUp() {
        pedidoRepository = mock(PedidoRepository.class);
        service = new PagamentoServiceImpl();
        service.pedidoRepository = pedidoRepository;

        mesa = new Mesa();
        mesa.setEstoque(5);

        pedido = new Pedido();
        pedido.setId(1L);
        pedido.setStatus(StatusPedido.ABERTO);
        ItemPedido item = new ItemPedido();
        item.setMesa(mesa);
        item.setQuantidade(2);
        item.setValorUnitario(new BigDecimal("100.00"));
        pedido.adicionarItem(item);

        Pagamento pagamento = new Pagamento();
        pagamento.setForma(FormaPagamento.PIX);
        pagamento.setStatus(StatusPagamento.PENDENTE);
        pedido.setPagamento(pagamento);

        when(pedidoRepository.findByIdComDetalhes(1L)).thenReturn(pedido);
    }

    @Test
    @DisplayName("aprovar: pagamento APROVADO com data e pedido PAGO")
    void aprovar_pendente() {
        service.aprovar(1L);

        assertEquals(StatusPagamento.APROVADO, pedido.getPagamento().getStatus());
        assertNotNull(pedido.getPagamento().getDataPagamento());
        assertEquals(StatusPedido.PAGO, pedido.getStatus());
        assertEquals(5, mesa.getEstoque().intValue());
    }

    @Test
    @DisplayName("recusar: pagamento RECUSADO, pedido CANCELADO e estoque devolvido")
    void recusar_pendente() {
        service.recusar(1L);

        assertEquals(StatusPagamento.RECUSADO, pedido.getPagamento().getStatus());
        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
        assertEquals(7, mesa.getEstoque().intValue());
    }

    @Test
    @DisplayName("aprovar: pedido já pago lança conflito (409)")
    void aprovar_jaPago_lancaConflito() {
        service.aprovar(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.aprovar(1L));
        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("recusar: pedido cancelado lança conflito (409) e não devolve estoque de novo")
    void recusar_cancelado_lancaConflito() {
        pedido.setStatus(StatusPedido.CANCELADO);

        assertThrows(BusinessValidationException.class, () -> service.recusar(1L));
        assertEquals(5, mesa.getEstoque().intValue());
    }

    @Test
    @DisplayName("aprovar: pedido inexistente lança NotFound (404)")
    void aprovar_inexistente() {
        when(pedidoRepository.findByIdComDetalhes(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.aprovar(99L));
    }
}
