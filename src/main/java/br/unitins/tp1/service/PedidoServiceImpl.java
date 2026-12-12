package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import br.unitins.tp1.dto.CriarPedidoDTO;
import br.unitins.tp1.dto.ItemPedidoDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.model.Pagamento;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.PedidoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PedidoServiceImpl implements PedidoService {

    @Inject
    PedidoRepository repository;

    @Inject
    MesaService mesaService;

    @Inject
    EnderecoService enderecoService;

    // Compra: valida itens e estoque, baixa o estoque, calcula o total e cria o pagamento PENDENTE
    @Override
    @Transactional
    public Pedido criar(Usuario comprador, CriarPedidoDTO dto) {
        // o endereço precisa ser do próprio cliente (senão 404)
        Endereco endereco = enderecoService.findById(dto.enderecoId(), comprador.getPessoa().getId());

        Pedido pedido = new Pedido();
        pedido.setNumero("PED-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT));
        pedido.setDataPedido(LocalDateTime.now());
        pedido.setStatus(StatusPedido.ABERTO);
        pedido.setComprador(comprador);
        pedido.setEnderecoEntrega(formatarEndereco(endereco));

        Set<Long> mesasInformadas = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedidoDTO itemDTO : dto.itens()) {
            if (!mesasInformadas.add(itemDTO.mesaId())) {
                throw new BusinessValidationException(Response.Status.BAD_REQUEST,
                        "A mesma mesa não pode aparecer duas vezes no pedido: use a quantidade");
            }

            Mesa mesa = mesaService.findById(itemDTO.mesaId());
            if (mesa.getEstoque() < itemDTO.quantidade()) {
                throw new BusinessValidationException(Response.Status.CONFLICT,
                        "Estoque insuficiente para a mesa " + mesa.getModelo() + " (disponível: " + mesa.getEstoque() + ")");
            }
            mesa.setEstoque(mesa.getEstoque() - itemDTO.quantidade());

            ItemPedido item = new ItemPedido();
            item.setMesa(mesa);
            item.setQuantidade(itemDTO.quantidade());
            item.setValorUnitario(mesa.getPreco());
            pedido.adicionarItem(item);
            total = total.add(item.getSubtotal());
        }
        pedido.setValorTotal(total);

        Pagamento pagamento = new Pagamento();
        pagamento.setValor(total);
        pagamento.setForma(dto.formaPagamento());
        pagamento.setStatus(StatusPagamento.PENDENTE);
        pedido.setPagamento(pagamento);

        repository.persist(pedido);
        return pedido;
    }

    // Cliente só vê os próprios pedidos (o de outro responde 404); o administrador vê todos
    @Override
    public Pedido buscarVisivel(Long pedidoId, Long usuarioId, boolean podeGerenciar) {
        Pedido pedido = obter(pedidoId);
        if (!podeGerenciar && !pedido.getComprador().getId().equals(usuarioId)) {
            throw new NotFoundException("Pedido não encontrado");
        }
        return pedido;
    }

    @Override
    public List<Pedido> listarDoComprador(Long compradorId) {
        return repository.findByComprador(compradorId);
    }

    @Override
    public List<Pedido> listarTodos(StatusPedido status) {
        return status == null ? repository.findAllComDetalhes() : repository.findByStatus(status);
    }

    @Override
    @Transactional
    public Pedido cancelar(Long pedidoId, Long usuarioId, boolean podeGerenciar) {
        Pedido pedido = buscarVisivel(pedidoId, usuarioId, podeGerenciar);
        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Somente pedidos abertos podem ser cancelados");
        }
        pedido.setStatus(StatusPedido.CANCELADO);
        pedido.devolverEstoque();
        return pedido;
    }

    Pedido obter(Long id) {
        Pedido pedido = repository.findByIdComDetalhes(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido não encontrado");
        }
        return pedido;
    }

    static String formatarEndereco(Endereco e) {
        String complemento = (e.getComplemento() == null || e.getComplemento().isBlank()) ? "" : " - " + e.getComplemento();
        return e.getLogradouro() + ", " + e.getNumero() + complemento + " - " + e.getBairro()
                + ", " + e.getCidade() + "/" + e.getEstado() + " - CEP " + e.getCep();
    }
}
