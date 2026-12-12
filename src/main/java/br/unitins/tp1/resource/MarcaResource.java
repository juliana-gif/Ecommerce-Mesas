package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.MarcaDTO;
import br.unitins.tp1.dto.MarcaResponseDTO;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.service.MarcaService;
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

@Path("/marcas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
public class MarcaResource {

    private static final Logger LOG = Logger.getLogger(MarcaResource.class);

    @Inject
    MarcaService service;

    @GET
    public Response listar() {
        LOG.debug("Listando marcas");
        return Response.ok(service.findAll().stream().map(MarcaResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Buscando marca por id: %d", id);
        return Response.ok(MarcaResponseDTO.fromEntity(buscarMarca(id))).build();
    }

    @POST
    public Response inserir(@Valid MarcaDTO dto) {
        LOG.infof("Cadastrando nova marca: %s", dto.nome());
        Marca marca = new Marca();
        marca.setNome(dto.nome());
        marca.setPaisOrigem(dto.paisOrigem());
        return Response.status(Response.Status.CREATED)
                .entity(MarcaResponseDTO.fromEntity(service.create(marca))).build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid MarcaDTO dto) {
        LOG.infof("Atualizando marca id: %d", id);
        Marca marca = new Marca();
        marca.setNome(dto.nome());
        marca.setPaisOrigem(dto.paisOrigem());
        service.update(id, marca);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Excluindo marca id: %d", id);
        service.delete(id);
        return Response.noContent().build();
    }

    private Marca buscarMarca(Long id) {
        Marca marca = service.findById(id);
        if (marca == null) {
            throw new NotFoundException("Marca não encontrada");
        }
        return marca;
    }
}