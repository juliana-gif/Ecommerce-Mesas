package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class UsuarioServiceTest {

    // Hash gerado uma vez só: BCrypt custo 12 é lento de propósito
    private static final String HASH_SENHA123 = Usuario.gerarHash("senha123");

    private UsuarioService service;
    private UsuarioRepository usuarioRepository;
    private ClienteRepository clienteRepository;
    private EnderecoRepository enderecoRepository;
    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        clienteRepository = mock(ClienteRepository.class);
        enderecoRepository = mock(EnderecoRepository.class);
        tokenService = mock(TokenService.class);

        service = new UsuarioService();
        service.usuarioRepository = usuarioRepository;
        service.clienteRepository = clienteRepository;
        service.enderecoRepository = enderecoRepository;
        service.tokenService = tokenService;
    }

    private Usuario usuario(Long id, String login, Perfil... perfis) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setLogin(login);
        usuario.setSenha(HASH_SENHA123);
        usuario.setPerfis(EnumSet.of(perfis[0], perfis));
        return usuario;
    }

    // ---------- autenticar ----------

    @Test
    @DisplayName("autenticar: login e senha corretos devolvem o usuário")
    void autenticar_credenciaisCorretas_devolveUsuario() {
        Usuario usuario = usuario(1L, "maria@email.com", Perfil.CLIENTE);
        when(usuarioRepository.findByLogin("maria@email.com")).thenReturn(Optional.of(usuario));

        assertSame(usuario, service.autenticar("maria@email.com", "senha123"));
    }

    @Test
    @DisplayName("autenticar: login é comparado sem diferenciar maiúsculas e espaços")
    void autenticar_normalizaLogin() {
        Usuario usuario = usuario(1L, "maria@email.com", Perfil.CLIENTE);
        when(usuarioRepository.findByLogin("maria@email.com")).thenReturn(Optional.of(usuario));

        assertSame(usuario, service.autenticar("  Maria@Email.com ", "senha123"));
    }

    @Test
    @DisplayName("autenticar: senha errada lança 401")
    void autenticar_senhaErrada_lanca401() {
        when(usuarioRepository.findByLogin("maria@email.com"))
                .thenReturn(Optional.of(usuario(1L, "maria@email.com", Perfil.CLIENTE)));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.autenticar("maria@email.com", "errada"));

        assertEquals(Response.Status.UNAUTHORIZED, erro.getStatus());
        assertEquals("Login ou senha inválidos", erro.getMessage());
    }

    @Test
    @DisplayName("autenticar: login inexistente lança 401 com a mesma mensagem da senha errada")
    void autenticar_loginInexistente_lanca401() {
        when(usuarioRepository.findByLogin("ninguem@email.com")).thenReturn(Optional.empty());

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.autenticar("ninguem@email.com", "senha123"));

        assertEquals(Response.Status.UNAUTHORIZED, erro.getStatus());
        assertEquals("Login ou senha inválidos", erro.getMessage());
    }

    // ---------- gerarToken ----------

    @Test
    @DisplayName("gerarToken: envia id, login e nomes dos perfis ao TokenService")
    void gerarToken_enviaPerfisPeloNome() {
        Usuario admin = usuario(7L, "admin@mesas.com", Perfil.ADM);
        when(tokenService.gerarToken(7L, "admin@mesas.com", Set.of("ADM"))).thenReturn("token-jwt");

        assertEquals("token-jwt", service.gerarToken(admin));
    }

    // ---------- cadastro ----------

    @Test
    @DisplayName("cadastrarSimples: cria cliente e usuário CLIENTE com senha em hash")
    void cadastrarSimples_criaClienteEUsuario() {
        when(usuarioRepository.findByLogin("joao@email.com")).thenReturn(Optional.empty());

        Usuario usuario = service.cadastrarSimples("João", "Joao@Email.com", "senha123");

        assertEquals("joao@email.com", usuario.getLogin());
        assertEquals(Set.of(Perfil.CLIENTE), usuario.getPerfis());
        assertNotEquals("senha123", usuario.getSenha());
        assertTrue(Usuario.validarSenha("senha123", usuario.getSenha()));

        Cliente cliente = assertInstanceOf(Cliente.class, usuario.getPessoa());
        assertEquals("João", cliente.getNome());
        assertEquals("joao@email.com", cliente.getEmail());
        assertNull(cliente.getCpf());
        verify(clienteRepository).persist(cliente);
        verify(usuarioRepository).persist(usuario);
    }

    @Test
    @DisplayName("cadastrarCompleto: grava cpf, telefone e data de nascimento")
    void cadastrarCompleto_gravaDadosExtras() {
        when(usuarioRepository.findByLogin("joao@email.com")).thenReturn(Optional.empty());
        when(clienteRepository.existsByCpf("12345678909")).thenReturn(false);

        service.cadastrarCompleto("João", "joao@email.com", "senha123",
                "12345678909", "63999998888", LocalDate.of(2000, 1, 10), null);

        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepository).persist(captor.capture());
        Cliente cliente = captor.getValue();
        assertEquals("12345678909", cliente.getCpf());
        assertEquals("63999998888", cliente.getTelefone());
        assertEquals(LocalDate.of(2000, 1, 10), cliente.getDataNascimento());
    }

    @Test
    @DisplayName("cadastro: email já usado lança conflito (409) e não grava nada")
    void cadastro_emailDuplicado_lancaConflito() {
        when(usuarioRepository.findByLogin("maria@email.com"))
                .thenReturn(Optional.of(usuario(1L, "maria@email.com", Perfil.CLIENTE)));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.cadastrarSimples("Maria", "maria@email.com", "senha123"));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        verify(clienteRepository, never()).persist(any(Cliente.class));
        verify(usuarioRepository, never()).persist(any(Usuario.class));
    }

    @Test
    @DisplayName("cadastrarCompleto: CPF já usado lança conflito (409) e não grava nada")
    void cadastroCompleto_cpfDuplicado_lancaConflito() {
        when(usuarioRepository.findByLogin("joao@email.com")).thenReturn(Optional.empty());
        when(clienteRepository.existsByCpf(eq("12345678909"))).thenReturn(true);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.cadastrarCompleto("João", "joao@email.com", "senha123",
                        "12345678909", "63999998888", LocalDate.of(2000, 1, 10), null));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Já existe um cliente com este CPF", erro.getMessage());
        verify(clienteRepository, never()).persist(any(Cliente.class));
    }

    // ---------- obterUsuarioById ----------

    @Test
    @DisplayName("obterUsuarioById: id inexistente lança NotFound (404)")
    void obterUsuarioById_inexistente_lancaNotFound() {
        when(usuarioRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.obterUsuarioById(99L));
    }

    // ---------- cadastro completo com endereço ----------

    @Test
    @DisplayName("cadastrarCompleto: grava o endereço ligado ao novo cliente")
    void cadastrarCompleto_gravaEndereco() {
        when(usuarioRepository.findByLogin("joao@email.com")).thenReturn(Optional.empty());
        Endereco endereco = new Endereco();
        endereco.setCidade("Palmas");

        Usuario usuario = service.cadastrarCompleto("João", "joao@email.com", "senha123",
                "12345678909", "63999998888", LocalDate.of(2000, 1, 10), endereco);

        verify(enderecoRepository).persist(endereco);
        assertSame(usuario.getPessoa(), endereco.getPessoa());
    }

    @Test
    @DisplayName("cadastrarSimples: não grava endereço")
    void cadastrarSimples_naoGravaEndereco() {
        when(usuarioRepository.findByLogin("joao@email.com")).thenReturn(Optional.empty());

        service.cadastrarSimples("João", "joao@email.com", "senha123");

        verify(enderecoRepository, never()).persist(any(Endereco.class));
    }

    // ---------- atualizarDados ----------

    private Usuario usuarioCliente() {
        Cliente cliente = new Cliente();
        cliente.setId(4L);
        cliente.setNome("Maria");
        cliente.setCpf("12345678909");
        Usuario usuario = usuario(2L, "maria@email.com", Perfil.CLIENTE);
        usuario.setPessoa(cliente);
        return usuario;
    }

    @Test
    @DisplayName("atualizarDados: cliente tem nome, telefone, cpf e data de nascimento alterados")
    void atualizarDados_cliente_alteraTudo() {
        Usuario usuario = usuarioCliente();
        when(usuarioRepository.findById(2L)).thenReturn(usuario);
        when(clienteRepository.existsByCpfEmOutroCliente("98765432100", 4L)).thenReturn(false);

        service.atualizarDados(2L, "Maria Silva", "63911112222", "98765432100", LocalDate.of(1998, 4, 15));

        Cliente cliente = (Cliente) usuario.getPessoa();
        assertEquals("Maria Silva", cliente.getNome());
        assertEquals("63911112222", cliente.getTelefone());
        assertEquals("98765432100", cliente.getCpf());
        assertEquals(LocalDate.of(1998, 4, 15), cliente.getDataNascimento());
    }

    @Test
    @DisplayName("atualizarDados: CPF de outro cliente lança conflito (409) e não altera")
    void atualizarDados_cpfDeOutroCliente_lancaConflito() {
        Usuario usuario = usuarioCliente();
        when(usuarioRepository.findById(2L)).thenReturn(usuario);
        when(clienteRepository.existsByCpfEmOutroCliente("98765432100", 4L)).thenReturn(true);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.atualizarDados(2L, "Maria", null, "98765432100", null));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("12345678909", ((Cliente) usuario.getPessoa()).getCpf());
    }

    @Test
    @DisplayName("atualizarDados: administrador só altera nome e telefone")
    void atualizarDados_admin_ignoraCpf() {
        Pessoa pessoa = new Pessoa();
        Usuario admin = usuario(1L, "admin@mesas.com", Perfil.ADM);
        admin.setPessoa(pessoa);
        when(usuarioRepository.findById(1L)).thenReturn(admin);

        service.atualizarDados(1L, "Admin Novo", "63900000000", "98765432100", null);

        assertEquals("Admin Novo", pessoa.getNome());
        assertEquals("63900000000", pessoa.getTelefone());
        verify(clienteRepository, never()).existsByCpfEmOutroCliente(any(), any());
    }

    // ---------- alterarSenha ----------

    @Test
    @DisplayName("alterarSenha: senha atual correta grava o hash da nova senha")
    void alterarSenha_valida_gravaNovoHash() {
        Usuario usuario = usuario(2L, "maria@email.com", Perfil.CLIENTE);
        when(usuarioRepository.findById(2L)).thenReturn(usuario);

        service.alterarSenha(2L, "senha123", "novaSenha1");

        assertTrue(Usuario.validarSenha("novaSenha1", usuario.getSenha()));
    }

    @Test
    @DisplayName("alterarSenha: senha atual errada lança 400 e mantém a senha")
    void alterarSenha_senhaAtualErrada_lanca400() {
        Usuario usuario = usuario(2L, "maria@email.com", Perfil.CLIENTE);
        when(usuarioRepository.findById(2L)).thenReturn(usuario);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.alterarSenha(2L, "errada", "novaSenha1"));

        assertEquals(Response.Status.BAD_REQUEST, erro.getStatus());
        assertSame(HASH_SENHA123, usuario.getSenha());
    }

    @Test
    @DisplayName("alterarSenha: nova senha igual à atual lança 400")
    void alterarSenha_igualAtual_lanca400() {
        when(usuarioRepository.findById(2L)).thenReturn(usuario(2L, "maria@email.com", Perfil.CLIENTE));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.alterarSenha(2L, "senha123", "senha123"));

        assertEquals("A nova senha não pode ser igual à senha atual", erro.getMessage());
    }
}
