package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.CorDTO;
import br.unitins.tp1.dto.CorResponseDTO;
import br.unitins.tp1.model.Cor;
import br.unitins.tp1.service.CorService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/cores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
public class CorResource {

    private static final Logger LOG = Logger.getLogger(CorResource.class);

    @Inject
    CorService service;

    @GET
    public Response listar() {
        LOG.debug("Listando cores");
        return Response.ok(service.findAll().stream().map(CorResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Buscando cor por id: %d", id);
        return Response.ok(CorResponseDTO.fromEntity(buscarCor(id))).build();
    }

    @POST
    public Response inserir(@Valid CorDTO dto) {
        LOG.infof("Cadastrando nova cor: %s", dto.nome());
        Cor cor = new Cor();
        cor.setNome(dto.nome());
        cor.setCodigoHexadecimal(dto.codigoHexadecimal());
        return Response.status(Response.Status.CREATED)
                .entity(CorResponseDTO.fromEntity(service.create(cor))).build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid CorDTO dto) {
        LOG.infof("Atualizando cor id: %d", id);
        Cor cor = new Cor();
        cor.setNome(dto.nome());
        cor.setCodigoHexadecimal(dto.codigoHexadecimal());
        service.update(id, cor);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Excluindo cor id: %d", id);
        service.delete(id);
        return Response.noContent().build();
    }

    private Cor buscarCor(Long id) {
        Cor cor = service.findById(id);
        if (cor == null) {
            throw new NotFoundException("Cor não encontrada");
        }
        return cor;
    }
}