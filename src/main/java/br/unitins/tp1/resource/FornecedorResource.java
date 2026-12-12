package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.FornecedorDTO;
import br.unitins.tp1.dto.FornecedorResponseDTO;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.model.Marca;
import br.unitins.tp1.service.FornecedorService;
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

@Path("/fornecedores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADM")
public class FornecedorResource {

    private static final Logger LOG = Logger.getLogger(FornecedorResource.class);

    @Inject
    FornecedorService service;
    @Inject
    MarcaService marcaService;

    @GET
    public Response listar() {
        LOG.debug("Listando fornecedores");
        return Response.ok(service.findAll().stream().map(FornecedorResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Buscando fornecedor por id: %d", id);
        return Response.ok(FornecedorResponseDTO.fromEntity(buscarFornecedor(id))).build();
    }

    @POST
    public Response inserir(@Valid FornecedorDTO dto) {
        LOG.infof("Cadastrando novo fornecedor da marca id: %d", dto.marcaId());
        Fornecedor fornecedor = new Fornecedor();
        preencherFornecedor(fornecedor, dto);
        return Response.status(Response.Status.CREATED)
                .entity(FornecedorResponseDTO.fromEntity(service.create(fornecedor))).build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid FornecedorDTO dto) {
        LOG.infof("Atualizando fornecedor id: %d", id);
        Fornecedor fornecedor = new Fornecedor();
        preencherFornecedor(fornecedor, dto);
        service.update(id, fornecedor);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Excluindo fornecedor id: %d", id);
        service.delete(id);
        return Response.noContent().build();
    }

    private Fornecedor buscarFornecedor(Long id) {
        Fornecedor fornecedor = service.findById(id);
        if (fornecedor == null) {
            throw new NotFoundException("Fornecedor não encontrado");
        }
        return fornecedor;
    }

    private void preencherFornecedor(Fornecedor fornecedor, FornecedorDTO dto) {
        fornecedor.setNome(dto.nome());
        fornecedor.setCnpj(dto.cnpj());
        fornecedor.setTelefone(dto.telefone());
        fornecedor.setEmail(dto.email());

        Marca marca = marcaService.findById(dto.marcaId());
        if (marca == null) {
            throw new NotFoundException("Marca não encontrada");
        }
        fornecedor.setMarca(marca);
    }
}