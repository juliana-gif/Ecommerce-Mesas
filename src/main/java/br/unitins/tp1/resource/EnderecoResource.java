package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.service.EnderecoService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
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

// Endereços do cliente logado: a pessoa dona vem sempre do token, nunca do corpo da requisição.
// Logs: só ids. O endereço em si (rua, CEP, cidade) é dado pessoal e não vai para o log.
@Path("/enderecos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("CLIENTE")
public class EnderecoResource {

    private static final Logger LOG = Logger.getLogger(EnderecoResource.class);

    @Inject
    EnderecoService service;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @GET
    public Response listarMeusEnderecos() {
        Long pessoaId = pessoaLogada().getId();
        LOG.debugf("Listando endereços da pessoa id %d", pessoaId);
        return Response.ok(service.findByPessoa(pessoaId).stream()
                .map(EnderecoResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        Long pessoaId = pessoaLogada().getId();
        LOG.debugf("Buscando endereço id %d da pessoa id %d", id, pessoaId);
        return Response.ok(EnderecoResponseDTO.fromEntity(service.findById(id, pessoaId))).build();
    }

    @POST
    public Response inserir(@Valid EnderecoDTO dto) {
        Pessoa pessoa = pessoaLogada();
        Endereco endereco = montar(dto);
        endereco.setPessoa(pessoa);
        Endereco criado = service.create(endereco);
        LOG.infof("Endereço id %d cadastrado para a pessoa id %d", criado.getId(), pessoa.getId());
        return Response.status(Response.Status.CREATED)
                .entity(EnderecoResponseDTO.fromEntity(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @Valid EnderecoDTO dto) {
        Long pessoaId = pessoaLogada().getId();
        LOG.infof("Atualizando endereço id %d da pessoa id %d", id, pessoaId);
        service.update(id, pessoaId, montar(dto));
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        Long pessoaId = pessoaLogada().getId();
        LOG.infof("Excluindo endereço id %d da pessoa id %d", id, pessoaId);
        service.delete(id, pessoaId);
        return Response.noContent().build();
    }

    private Pessoa pessoaLogada() {
        return usuarioAutenticadoService.obter().getPessoa();
    }

    // Também usado no cadastro completo (AutenticacaoResource)
    static Endereco montar(EnderecoDTO dto) {
        Endereco endereco = new Endereco();
        endereco.setLogradouro(dto.logradouro());
        endereco.setNumero(dto.numero());
        endereco.setComplemento(dto.complemento());
        endereco.setBairro(dto.bairro());
        endereco.setCidade(dto.cidade());
        endereco.setEstado(dto.estado());
        endereco.setCep(dto.cep());
        return endereco;
    }
}
