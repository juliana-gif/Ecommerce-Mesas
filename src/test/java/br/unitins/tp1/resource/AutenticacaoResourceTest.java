package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.AtualizarUsuarioDTO;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.RecuperacaoSenhaService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import br.unitins.tp1.service.UsuarioService;
import jakarta.ws.rs.core.Response;

class AutenticacaoResourceTest {

    private AutenticacaoResource resource;
    private UsuarioService usuarioService;
    private UsuarioAutenticadoService usuarioAutenticadoService;
    private RecuperacaoSenhaService recuperacaoSenhaService;

    @BeforeEach
    void setUp() {
        usuarioService = mock(UsuarioService.class);
        usuarioAutenticadoService = mock(UsuarioAutenticadoService.class);

        resource = new AutenticacaoResource();
        resource.usuarioService = usuarioService;
        resource.usuarioAutenticadoService = usuarioAutenticadoService;
        recuperacaoSenhaService = mock(RecuperacaoSenhaService.class);
        resource.recuperacaoSenhaService = recuperacaoSenhaService;
    }

    // ---------- esqueci / redefinir senha ----------

    @Test
    @DisplayName("esqueciSenha: sempre retorna 202 e delega ao service")
    void esqueciSenha_retorna202() {
        Response response = resource.esqueciSenha(new EsqueciSenhaDTO("maria@email.com"));

        assertEquals(202, response.getStatus());
        verify(recuperacaoSenhaService).solicitar("maria@email.com");
    }

    @Test
    @DisplayName("redefinirSenha: token válido retorna 204")
    void redefinirSenha_retorna204() {
        Response response = resource.redefinirSenha(new RedefinirSenhaDTO("token-abc", "nova123"));

        assertEquals(204, response.getStatus());
        verify(recuperacaoSenhaService).redefinir("token-abc", "nova123");
    }

    @Test
    @DisplayName("esqueciSenha: falha inesperada (ex.: servidor de email) é registrada e propagada")
    void esqueciSenha_falhaInesperada_propaga() {
        doThrow(new IllegalStateException("SMTP fora do ar")).when(recuperacaoSenhaService).solicitar("maria@email.com");

        assertThrows(IllegalStateException.class,
                () -> resource.esqueciSenha(new EsqueciSenhaDTO("maria@email.com")));
    }

    @Test
    @DisplayName("redefinirSenha: token inválido propaga 400")
    void redefinirSenha_tokenInvalido_propaga400() {
        doThrow(new BusinessValidationException(Response.Status.BAD_REQUEST, "Token inválido ou expirado"))
                .when(recuperacaoSenhaService).redefinir("errado", "nova123");

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.redefinirSenha(new RedefinirSenhaDTO("errado", "nova123")));

        assertEquals(Response.Status.BAD_REQUEST, erro.getStatus());
    }

    private Usuario cliente(Long id) {
        Cliente cliente = new Cliente();
        cliente.setId(10L);
        cliente.setNome("Maria");
        cliente.setEmail("maria@email.com");
        cliente.setTelefone("63988887777");
        cliente.setCpf("12345678909");
        cliente.setDataNascimento(LocalDate.of(1998, 4, 15));

        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setLogin("maria@email.com");
        usuario.setPerfis(EnumSet.of(Perfil.CLIENTE));
        usuario.setPessoa(cliente);
        return usuario;
    }

    private Usuario admin() {
        Pessoa pessoa = new Pessoa();
        pessoa.setNome("Administrador");
        pessoa.setEmail("admin@mesas.com");

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("admin@mesas.com");
        usuario.setPerfis(EnumSet.of(Perfil.ADM));
        usuario.setPessoa(pessoa);
        return usuario;
    }

    // ---------- login ----------

    @Test
    @DisplayName("login: credenciais válidas retornam 200 com token e perfis")
    void login_valido_retornaToken() {
        Usuario usuario = admin();
        when(usuarioService.autenticar("admin@mesas.com", "admin123")).thenReturn(usuario);
        when(usuarioService.gerarToken(usuario)).thenReturn("token-jwt");

        Response response = resource.login(new LoginDTO("admin@mesas.com", "admin123"));

        assertEquals(200, response.getStatus());
        TokenResponseDTO corpo = assertInstanceOf(TokenResponseDTO.class, response.getEntity());
        assertEquals("token-jwt", corpo.token());
        assertEquals(Set.of(Perfil.ADM), corpo.perfis());
        assertEquals(1L, corpo.usuarioId().longValue());
    }

    @Test
    @DisplayName("login: credenciais inválidas propagam 401 e não geram token")
    void login_invalido_propaga401() {
        when(usuarioService.autenticar("admin@mesas.com", "errada"))
                .thenThrow(new BusinessValidationException(Response.Status.UNAUTHORIZED, "Login ou senha inválidos"));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.login(new LoginDTO("admin@mesas.com", "errada")));

        assertEquals(Response.Status.UNAUTHORIZED, erro.getStatus());
        verify(usuarioService, never()).gerarToken(any(Usuario.class));
    }

    // ---------- cadastro ----------

    @Test
    @DisplayName("cadastrarSimples: retorna 201 com os dados do novo usuário")
    void cadastrarSimples_retorna201() {
        when(usuarioService.cadastrarSimples("Maria", "maria@email.com", "senha123")).thenReturn(cliente(2L));

        Response response = resource.cadastrarSimples(new CadastroSimplesDTO("Maria", "maria@email.com", "senha123"));

        assertEquals(201, response.getStatus());
        UsuarioResponseDTO corpo = assertInstanceOf(UsuarioResponseDTO.class, response.getEntity());
        assertEquals("maria@email.com", corpo.login());
        assertEquals(Set.of(Perfil.CLIENTE), corpo.perfis());
    }

    @Test
    @DisplayName("cadastrarCompleto: retorna 201 e envia o endereço montado ao service")
    void cadastrarCompleto_retorna201() {
        EnderecoDTO endereco = new EnderecoDTO("Rua NE 5", "12", "Apto 302", "Plano Diretor Norte",
                "Palmas", "TO", "77006020");
        CadastroCompletoDTO dto = new CadastroCompletoDTO("Maria", "maria@email.com", "senha123",
                "12345678909", "63988887777", LocalDate.of(1998, 4, 15), endereco);
        when(usuarioService.cadastrarCompleto(eq("Maria"), eq("maria@email.com"), eq("senha123"),
                eq("12345678909"), eq("63988887777"), eq(LocalDate.of(1998, 4, 15)), any(Endereco.class)))
                .thenReturn(cliente(2L));

        Response response = resource.cadastrarCompleto(dto);

        assertEquals(201, response.getStatus());
        UsuarioResponseDTO corpo = assertInstanceOf(UsuarioResponseDTO.class, response.getEntity());
        assertEquals("12345678909", corpo.cpf());
        assertEquals(LocalDate.of(1998, 4, 15), corpo.dataNascimento());

        ArgumentCaptor<Endereco> captor = ArgumentCaptor.forClass(Endereco.class);
        verify(usuarioService).cadastrarCompleto(eq("Maria"), eq("maria@email.com"), eq("senha123"),
                eq("12345678909"), eq("63988887777"), eq(LocalDate.of(1998, 4, 15)), captor.capture());
        assertEquals("Palmas", captor.getValue().getCidade());
        assertEquals("77006020", captor.getValue().getCep());
    }

    // ---------- editar dados e alterar senha ----------

    @Test
    @DisplayName("atualizarDados: usa o id do token e retorna 200 com os dados novos")
    void atualizarDados_usaIdDoToken() {
        Usuario logado = cliente(2L);
        when(usuarioAutenticadoService.obter()).thenReturn(logado);
        when(usuarioService.atualizarDados(2L, "Maria Silva", "63911112222", "12345678909",
                LocalDate.of(1998, 4, 15))).thenReturn(logado);

        Response response = resource.atualizarDados(new AtualizarUsuarioDTO("Maria Silva", "63911112222",
                "12345678909", LocalDate.of(1998, 4, 15)));

        assertEquals(200, response.getStatus());
        verify(usuarioService).atualizarDados(2L, "Maria Silva", "63911112222", "12345678909",
                LocalDate.of(1998, 4, 15));
    }

    @Test
    @DisplayName("alterarSenha: usa o id do token e retorna 204")
    void alterarSenha_retorna204() {
        when(usuarioAutenticadoService.obter()).thenReturn(cliente(2L));

        Response response = resource.alterarSenha(new AlterarSenhaDTO("cliente123", "novaSenha1"));

        assertEquals(204, response.getStatus());
        verify(usuarioService).alterarSenha(2L, "cliente123", "novaSenha1");
    }

    @Test
    @DisplayName("alterarSenha: senha atual errada propaga 400")
    void alterarSenha_senhaAtualErrada_propaga400() {
        when(usuarioAutenticadoService.obter()).thenReturn(cliente(2L));
        doThrow(new BusinessValidationException(Response.Status.BAD_REQUEST, "Senha atual inválida"))
                .when(usuarioService).alterarSenha(2L, "errada", "novaSenha1");

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.alterarSenha(new AlterarSenhaDTO("errada", "novaSenha1")));

        assertEquals(Response.Status.BAD_REQUEST, erro.getStatus());
    }

    // ---------- me ----------

    @Test
    @DisplayName("me: cliente autenticado recebe os próprios dados")
    void me_cliente_retornaDados() {
        when(usuarioAutenticadoService.obter()).thenReturn(cliente(2L));

        Response response = resource.obterDadosUsuario();

        assertEquals(200, response.getStatus());
        UsuarioResponseDTO corpo = assertInstanceOf(UsuarioResponseDTO.class, response.getEntity());
        assertEquals("Maria", corpo.nome());
        assertEquals("12345678909", corpo.cpf());
    }

    @Test
    @DisplayName("me: administrador (Pessoa sem ser Cliente) vem com cpf nulo")
    void me_admin_cpfNulo() {
        when(usuarioAutenticadoService.obter()).thenReturn(admin());

        UsuarioResponseDTO corpo = (UsuarioResponseDTO) resource.obterDadosUsuario().getEntity();

        assertEquals("Administrador", corpo.nome());
        assertNull(corpo.cpf());
        assertEquals(Set.of(Perfil.ADM), corpo.perfis());
    }
}
