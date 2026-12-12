package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import java.util.ArrayList;
import java.util.stream.Collectors;

import br.unitins.tp1.dto.MesaDTO;
import br.unitins.tp1.dto.MesaResponseDTO;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.service.CorService;
import br.unitins.tp1.service.FornecedorService;
import br.unitins.tp1.service.MarcaService;
import br.unitins.tp1.service.MaterialService;
import br.unitins.tp1.service.MesaService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/mesas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
public class MesaResource {

    private static final Logger LOG = Logger.getLogger(MesaResource.class);

    @Inject
    MesaService service;
    @Inject
    FornecedorService fornecedorService;
    @Inject
    CorService corService;
    @Inject
    MarcaService marcaService;
    @Inject
    MaterialService materialService;

    @GET
    public Response listar() {
        LOG.debug("Listando mesas");
        return Response.ok(service.findAll().stream()
        .map(MesaResponseDTO::fromEntity)
        .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Buscando mesa por id: %d", id);
        return Response.ok(MesaResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/material/{material}")
    public Response buscarPorMaterial(@PathParam("material") String material) {
        LOG.debugf("Buscando mesas por material: %s", material);
        return Response.ok(service.findByMaterial(material).stream().map(MesaResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/modelo/{modelo}")
    public Response buscarPorModelo(@PathParam("modelo") String modelo) {
        LOG.debugf("Buscando mesas por modelo: %s", modelo);
        return Response.ok(service.findByModelo(modelo).stream().map(MesaResponseDTO::fromEntity).toList()).build();
    }

    @POST
    public Response inserir(@Valid MesaDTO dto) {
        LOG.infof("Cadastrando nova mesa: %s", dto.modelo());
        Mesa mesa = service.create(montar(dto));
        return Response.status(Response.Status.CREATED).entity(MesaResponseDTO.fromEntity(mesa)).build();
    } 

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid MesaDTO dto) {
        LOG.infof("Atualizando mesa id: %d", id);
        service.update(id, montar(dto));
        return Response.noContent().build();
    } 

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Excluindo mesa id: %d", id);
        service.delete(id);
        return Response.noContent().build();
    }

    private Mesa montar(MesaDTO dto) {
    Mesa mesa = new Mesa();
    mesa.setModelo(dto.modelo());
    mesa.setDescricao(dto.descricao());
    mesa.setEstoque(dto.estoque());
    mesa.setPreco(dto.preco());
    mesa.setTamanho(dto.tamanho());
    mesa.setCor(corService.findById(dto.corId()));
    mesa.setMarca(marcaService.findById(dto.marcaId()));
    mesa.setFornecedor(fornecedorService.findById(dto.fornecedorId()));
    mesa.setMateriais(dto.materiaisIds().stream()
        .map(materialService::findById)
        .collect(Collectors.toCollection(ArrayList::new)));
    return mesa;
    }

}