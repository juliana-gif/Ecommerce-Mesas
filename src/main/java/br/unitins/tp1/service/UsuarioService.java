package br.unitins.tp1.service;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class UsuarioService {

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    EnderecoRepository enderecoRepository;

    @Inject
    TokenService tokenService;

    public Usuario autenticar(String login, String senha) {
        Usuario usuario = usuarioRepository.findByLogin(normalizarLogin(login))
                .orElseThrow(this::loginInvalido);

        if (!Usuario.validarSenha(senha, usuario.getSenha())) {
            throw loginInvalido();
        }
        return usuario;
    }

    public String gerarToken(Usuario usuario) {
        Set<String> perfis = usuario.getPerfis().stream()
                .map(Perfil::name)
                .collect(Collectors.toSet());
        return tokenService.gerarToken(usuario.getId(), usuario.getLogin(), perfis);
    }

    // Cadastro simples: só o necessário para entrar na loja (nome, email e senha)
    @Transactional
    public Usuario cadastrarSimples(String nome, String email, String senha) {
        return cadastrar(nome, email, senha, null, null, null, null);
    }

    // Cadastro completo: além do simples, cpf, telefone, data de nascimento e o primeiro endereço
    @Transactional
    public Usuario cadastrarCompleto(String nome, String email, String senha,
            String cpf, String telefone, LocalDate dataNascimento, Endereco endereco) {
        return cadastrar(nome, email, senha, cpf, telefone, dataNascimento, endereco);
    }

    private Usuario cadastrar(String nome, String email, String senha,
            String cpf, String telefone, LocalDate dataNascimento, Endereco endereco) {
        String login = normalizarLogin(email);

        if (usuarioRepository.findByLogin(login).isPresent()) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe um usuário com este email");
        }
        if (cpf != null && clienteRepository.existsByCpf(cpf)) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe um cliente com este CPF");
        }

        Cliente cliente = new Cliente();
        cliente.setNome(nome);
        cliente.setEmail(login);
        cliente.setTelefone(telefone);
        cliente.setCpf(cpf);
        cliente.setDataNascimento(dataNascimento);
        clienteRepository.persist(cliente);

        if (endereco != null) {
            endereco.setPessoa(cliente);
            enderecoRepository.persist(endereco);
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenha(Usuario.gerarHash(senha));
        usuario.setPerfis(EnumSet.of(Perfil.CLIENTE));
        usuario.setPessoa(cliente);
        usuarioRepository.persist(usuario);
        return usuario;
    }

    // Edição de dados do usuário logado. cpf e dataNascimento só existem para Cliente.
    @Transactional
    public Usuario atualizarDados(Long usuarioId, String nome, String telefone, String cpf, LocalDate dataNascimento) {
        Usuario usuario = obterUsuarioById(usuarioId);
        Pessoa pessoa = usuario.getPessoa();
        pessoa.setNome(nome);
        pessoa.setTelefone(telefone);

        if (pessoa instanceof Cliente cliente) {
            if (cpf != null && clienteRepository.existsByCpfEmOutroCliente(cpf, cliente.getId())) {
                throw new BusinessValidationException(Response.Status.CONFLICT, "Já existe um cliente com este CPF");
            }
            cliente.setCpf(cpf);
            cliente.setDataNascimento(dataNascimento);
        }
        return usuario;
    }

    @Transactional
    public void alterarSenha(Long usuarioId, String senhaAtual, String novaSenha) {
        Usuario usuario = obterUsuarioById(usuarioId);

        if (!Usuario.validarSenha(senhaAtual, usuario.getSenha())) {
            throw new BusinessValidationException(Response.Status.BAD_REQUEST, "Senha atual inválida");
        }
        if (senhaAtual.equals(novaSenha)) {
            throw new BusinessValidationException(Response.Status.BAD_REQUEST,
                    "A nova senha não pode ser igual à senha atual");
        }
        usuario.setSenha(Usuario.gerarHash(novaSenha));
    }

    public Usuario obterUsuarioById(Long id) {
        Usuario usuario = usuarioRepository.findById(id);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return usuario;
    }

    private String normalizarLogin(String login) {
        return login == null ? null : login.trim().toLowerCase(Locale.ROOT);
    }

    // Mesma mensagem para login inexistente e senha errada, para não revelar quais emails existem
    private BusinessValidationException loginInvalido() {
        return new BusinessValidationException(Response.Status.UNAUTHORIZED, "Login ou senha inválidos");
    }
}
