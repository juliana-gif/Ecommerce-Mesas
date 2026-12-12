package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.CriarPedidoDTO;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.Usuario;

public interface PedidoService {
    Pedido criar(Usuario comprador, CriarPedidoDTO dto);
    Pedido buscarVisivel(Long pedidoId, Long usuarioId, boolean podeGerenciar);
    List<Pedido> listarDoComprador(Long compradorId);
    List<Pedido> listarTodos(StatusPedido status);
    Pedido cancelar(Long pedidoId, Long usuarioId, boolean podeGerenciar);
}
