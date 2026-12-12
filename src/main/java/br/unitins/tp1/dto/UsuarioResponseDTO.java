package br.unitins.tp1.dto;

import java.time.LocalDate;
import java.util.Set;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.model.Usuario;

public record UsuarioResponseDTO(
        Long id,
        String login,
        String nome,
        String email,
        String telefone,
        String cpf,
        LocalDate dataNascimento,
        Set<Perfil> perfis) {

    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        Pessoa pessoa = usuario.getPessoa();
        Cliente cliente = pessoa instanceof Cliente c ? c : null;
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getTelefone(),
                cliente != null ? cliente.getCpf() : null,
                cliente != null ? cliente.getDataNascimento() : null,
                usuario.getPerfis());
    }
}
