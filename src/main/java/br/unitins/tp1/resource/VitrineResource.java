package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import java.util.List;

import br.unitins.tp1.dto.MesaDetalheResponseDTO;
import br.unitins.tp1.dto.MesaVitrineResponseDTO;
import br.unitins.tp1.model.Mesa;
import br.unitins.tp1.service.MesaService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// Endpoints públicos do e-commerce (vitrine). O CRUD administrativo fica em MesaResource.
@Path("/vitrine/mesas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@PermitAll
public class VitrineResource {

    private static final Logger LOG = Logger.getLogger(VitrineResource.class);

    @Inject
    MesaService service;

    @GET
    public Response buscar(@QueryParam("modelo") String modelo) {
        LOG.debugf("Vitrine: buscando mesas (filtro de modelo: %s)", modelo);
        List<Mesa> mesas = (modelo == null || modelo.isBlank())
                ? service.findAll()
                : service.findByModelo(modelo);
        return Response.ok(mesas.stream().map(MesaVitrineResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Vitrine: buscando detalhe da mesa id: %d", id);
        return Response.ok(MesaDetalheResponseDTO.fromEntity(service.findById(id))).build();
    }
}
