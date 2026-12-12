package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.CriarPedidoDTO;
import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.service.PagamentoService;
import br.unitins.tp1.service.PedidoService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// Logs: ids, número do pedido, quantidade de itens, valores e status. Nunca o endereço de entrega.
@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ "ADM", "CLIENTE" })
public class PedidoResource {

    private static final Logger LOG = Logger.getLogger(PedidoResource.class);

    @Inject
    PedidoService pedidoService;

    @Inject
    PagamentoService pagamentoService;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @Inject
    SecurityIdentity identity;

    // Compra de produtos
    @POST
    @RolesAllowed("CLIENTE")
    public Response comprar(@Valid CriarPedidoDTO dto) {
        var usuario = usuarioAutenticadoService.obter();
        LOG.infof("Usuário id %d iniciando compra com %d item(ns)", usuario.getId(), dto.itens().size());
        final Pedido pedido;
        try {
            pedido = pedidoService.criar(usuario, dto);
        } catch (BusinessValidationException e) {
            // WARN: compra recusada por regra de negócio (ex.: estoque insuficiente)
            LOG.warnf("Compra do usuário id %d recusada: %s", usuario.getId(), e.getMessage());
            throw e;
        }
        LOG.infof("Pedido %s criado: id %d, usuário id %d, total %s, pagamento %s",
                pedido.getNumero(), pedido.getId(), usuario.getId(), pedido.getValorTotal(), dto.formaPagamento());
        return Response.status(Response.Status.CREATED)
                .entity(PedidoResponseDTO.fromEntity(pedido))
                .build();
    }

    // Histórico de compras do cliente logado
    @GET
    @Path("/me")
    @RolesAllowed("CLIENTE")
    public Response historico() {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.debugf("Consultando histórico de compras do usuário id %d", usuarioId);
        return Response.ok(pedidoService.listarDoComprador(usuarioId).stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList()).build();
    }

    // Todos os pedidos, com filtro opcional ?status=ABERTO|PAGO|CANCELADO
    @GET
    @RolesAllowed("ADM")
    public Response listar(@QueryParam("status") StatusPedido status) {
        LOG.debugf("Administrador listando pedidos (filtro de status: %s)", status);
        return Response.ok(pedidoService.listarTodos(status).stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.debugf("Usuário id %d buscando o pedido id %d", usuarioId, id);
        return Response.ok(PedidoResponseDTO.fromEntity(
                pedidoService.buscarVisivel(id, usuarioId, podeGerenciar()))).build();
    }

    @POST
    @Path("/{id}/cancelar")
    public Response cancelar(@PathParam("id") Long id) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Usuário id %d cancelando o pedido id %d", usuarioId, id);
        return Response.ok(PedidoResponseDTO.fromEntity(
                pedidoService.cancelar(id, usuarioId, podeGerenciar()))).build();
    }

    @POST
    @Path("/{id}/pagamentos/aprovar")
    @RolesAllowed("ADM")
    public Response aprovarPagamento(@PathParam("id") Long id) {
        LOG.infof("Administrador aprovando o pagamento do pedido id %d", id);
        return Response.ok(PedidoResponseDTO.fromEntity(pagamentoService.aprovar(id))).build();
    }

    @POST
    @Path("/{id}/pagamentos/recusar")
    @RolesAllowed("ADM")
    public Response recusarPagamento(@PathParam("id") Long id) {
        LOG.infof("Administrador recusando o pagamento do pedido id %d", id);
        return Response.ok(PedidoResponseDTO.fromEntity(pagamentoService.recusar(id))).build();
    }

    private boolean podeGerenciar() {
        return identity.hasRole("ADM");
    }
}
