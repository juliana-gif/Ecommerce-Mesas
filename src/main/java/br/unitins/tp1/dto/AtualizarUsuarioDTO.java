package br.unitins.tp1.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Edição dos dados do usuário logado. O email não muda aqui porque ele é o login.
// cpf e dataNascimento só são gravados quando o usuário é Cliente.
public record AtualizarUsuarioDTO(
        @NotBlank(message = "O nome deve ser informado")
        @Size(min = 3, max = 80, message = "O nome deve ter entre 3 e 80 caracteres")
        String nome,
        @Pattern(regexp = "\\d{10,11}", message = "O telefone deve ter 10 ou 11 dígitos, com DDD")
        String telefone,
        @Pattern(regexp = "\\d{11}", message = "O CPF deve ter 11 dígitos, sem pontos e traço")
        String cpf,
        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate dataNascimento) {
}
