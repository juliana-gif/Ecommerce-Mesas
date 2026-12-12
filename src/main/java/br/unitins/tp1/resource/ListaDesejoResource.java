package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.MesaVitrineResponseDTO;
import br.unitins.tp1.service.ListaDesejoService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// Lista de desejos do cliente logado. Usa o DTO da vitrine (DTO do e-commerce, não do CRUD) para mostrar as mesas.
@Path("/lista-desejos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class ListaDesejoResource {

    private static final Logger LOG = Logger.getLogger(ListaDesejoResource.class);

    @Inject
    ListaDesejoService service;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @GET
    public Response listar() {
        Long clienteId = clienteLogadoId();
        LOG.debugf("Listando a lista de desejos do cliente id %d", clienteId);
        return Response.ok(service.listar(clienteId).stream()
                .map(MesaVitrineResponseDTO::fromEntity)
                .toList()).build();
    }

    @POST
    @Path("/{mesaId}")
    public Response adicionar(@PathParam("mesaId") Long mesaId) {
        Long clienteId = clienteLogadoId();
        LOG.infof("Cliente id %d adicionando a mesa id %d à lista de desejos", clienteId, mesaId);
        service.adicionar(clienteId, mesaId);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{mesaId}")
    public Response remover(@PathParam("mesaId") Long mesaId) {
        Long clienteId = clienteLogadoId();
        LOG.infof("Cliente id %d removendo a mesa id %d da lista de desejos", clienteId, mesaId);
        service.remover(clienteId, mesaId);
        return Response.noContent().build();
    }

    // Com o perfil CLIENTE, a pessoa do usuário é sempre um Cliente (mesmo id)
    private Long clienteLogadoId() {
        return usuarioAutenticadoService.obter().getPessoa().getId();
    }
}
