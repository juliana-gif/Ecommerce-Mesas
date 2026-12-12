package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.MaterialDTO;
import br.unitins.tp1.dto.MaterialResponseDTO;
import br.unitins.tp1.model.Material;
import br.unitins.tp1.service.MaterialService;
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

@Path("/materiais")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
public class MaterialResource {

    private static final Logger LOG = Logger.getLogger(MaterialResource.class);

    @Inject
    MaterialService service;

    @GET
    public Response listar() {
        LOG.debug("Listando materiais");
        return Response.ok(service.findAll().stream().map(MaterialResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Buscando material por id: %d", id);
        return Response.ok(MaterialResponseDTO.fromEntity(buscarMaterial(id))).build();
    }

    @POST
    public Response inserir(@Valid MaterialDTO dto) {
        LOG.infof("Cadastrando novo material: %s", dto.nome());
        Material material = new Material();
        material.setNome(dto.nome());
        return Response.status(Response.Status.CREATED)
                .entity(MaterialResponseDTO.fromEntity(service.create(material))).build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid MaterialDTO dto) {
        LOG.infof("Atualizando material id: %d", id);
        Material material = new Material();
        material.setNome(dto.nome());
        service.update(id, material);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Excluindo material id: %d", id);
        service.delete(id);
        return Response.noContent().build();
    }

    private Material buscarMaterial(Long id) {
        Material material = service.findById(id);
        if (material == null) {
            throw new NotFoundException("Material não encontrado");
        }
        return material;
    }
}