package br.unitins.tp1.resource;

import java.util.Map;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.AtualizarUsuarioDTO;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.RecuperacaoSenhaService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import br.unitins.tp1.service.UsuarioService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// Logs: nunca registrar senha, token, email/login, CPF ou telefone. Identificamos o usuário só pelo id.
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AutenticacaoResource {

    private static final Logger LOG = Logger.getLogger(AutenticacaoResource.class);

    @Inject
    UsuarioService usuarioService;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @Inject
    RecuperacaoSenhaService recuperacaoSenhaService;

    // Login único para administrador e cliente: o perfil vem dentro do token
    @POST
    @Path("/login")
    @PermitAll
    public Response login(@Valid LoginDTO dto) {
        final Usuario usuario;
        try {
            usuario = usuarioService.autenticar(dto.login(), dto.senha());
        } catch (BusinessValidationException e) {
            // WARN: falha de autenticação merece atenção (pode ser tentativa de invasão), mas sem gravar o login tentado
            LOG.warn("Falha de autenticação: login ou senha inválidos");
            throw e;
        }
        String token = usuarioService.gerarToken(usuario);
        LOG.infof("Login realizado com sucesso: usuário id %d, perfis %s", usuario.getId(), usuario.getPerfis());
        return Response.ok(new TokenResponseDTO(token, usuario.getLogin(), usuario.getPerfis(), usuario.getId()))
                .build();
    }

    @POST
    @Path("/cadastro")
    @PermitAll
    public Response cadastrarSimples(@Valid CadastroSimplesDTO dto) {
        LOG.info("Requisição de cadastro simples de cliente");
        Usuario usuario = usuarioService.cadastrarSimples(dto.nome(), dto.email(), dto.senha());
        LOG.infof("Cadastro simples concluído: usuário id %d", usuario.getId());
        return Response.status(Response.Status.CREATED).entity(UsuarioResponseDTO.fromEntity(usuario)).build();
    }

    @POST
    @Path("/cadastro-completo")
    @PermitAll
    public Response cadastrarCompleto(@Valid CadastroCompletoDTO dto) {
        LOG.info("Requisição de cadastro completo de cliente");
        Usuario usuario = usuarioService.cadastrarCompleto(dto.nome(), dto.email(), dto.senha(),
                dto.cpf(), dto.telefone(), dto.dataNascimento(), EnderecoResource.montar(dto.endereco()));
        LOG.infof("Cadastro completo concluído: usuário id %d", usuario.getId());
        return Response.status(Response.Status.CREATED).entity(UsuarioResponseDTO.fromEntity(usuario)).build();
    }

    @GET
    @Path("/me")
    @RolesAllowed({ "ADM", "CLIENTE" })
    public Response obterDadosUsuario() {
        Usuario usuario = usuarioAutenticadoService.obter();
        LOG.debugf("Consultando dados do usuário id %d", usuario.getId());
        return Response.ok(UsuarioResponseDTO.fromEntity(usuario)).build();
    }

    @PUT
    @Path("/me")
    @RolesAllowed({ "ADM", "CLIENTE" })
    public Response atualizarDados(@Valid AtualizarUsuarioDTO dto) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        LOG.infof("Atualizando dados do usuário id %d", usuarioId);
        Usuario usuario = usuarioService.atualizarDados(usuarioId, dto.nome(), dto.telefone(),
                dto.cpf(), dto.dataNascimento());
        return Response.ok(UsuarioResponseDTO.fromEntity(usuario)).build();
    }

    @PUT
    @Path("/alterar-senha")
    @RolesAllowed({ "ADM", "CLIENTE" })
    public Response alterarSenha(@Valid AlterarSenhaDTO dto) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        try {
            usuarioService.alterarSenha(usuarioId, dto.senhaAtual(), dto.novaSenha());
        } catch (BusinessValidationException e) {
            LOG.warnf("Alteração de senha recusada para o usuário id %d: %s", usuarioId, e.getMessage());
            throw e;
        }
        LOG.infof("Senha alterada: usuário id %d", usuarioId);
        return Response.noContent().build();
    }

    // Esqueci minha senha: sempre 202, exista o email ou não (não revela quem tem conta)
    @POST
    @Path("/esqueci-senha")
    @PermitAll
    public Response esqueciSenha(@Valid EsqueciSenhaDTO dto) {
        // o email informado não vai para o log: registrar quais emails foram consultados revelaria quem tem conta
        LOG.info("Solicitação de recuperação de senha recebida");
        try {
            recuperacaoSenhaService.solicitar(dto.email());
        } catch (RuntimeException e) {
            // ERROR: falha inesperada (ex.: servidor de email fora do ar) que precisa de intervenção
            LOG.error("Erro ao processar a solicitação de recuperação de senha", e);
            throw e;
        }
        return Response.accepted()
                .entity(Map.of("mensagem",
                        "Se o email estiver cadastrado, você receberá as instruções para redefinir a senha"))
                .build();
    }

    @POST
    @Path("/redefinir-senha")
    @PermitAll
    public Response redefinirSenha(@Valid RedefinirSenhaDTO dto) {
        try {
            recuperacaoSenhaService.redefinir(dto.token(), dto.novaSenha());
        } catch (BusinessValidationException e) {
            LOG.warn("Tentativa de redefinir senha com token inválido ou expirado");
            throw e;
        }
        LOG.info("Senha redefinida pelo fluxo de recuperação");
        return Response.noContent().build();
    }
}
