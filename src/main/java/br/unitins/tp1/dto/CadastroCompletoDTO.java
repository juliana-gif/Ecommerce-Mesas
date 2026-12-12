package br.unitins.tp1.dto;

import java.time.LocalDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroCompletoDTO(
        @NotBlank(message = "O nome deve ser informado")
        @Size(min = 3, max = 80, message = "O nome deve ter entre 3 e 80 caracteres")
        String nome,
        @NotBlank(message = "O email deve ser informado")
        @Email(message = "Informe um email válido")
        String email,
        @NotBlank(message = "A senha deve ser informada")
        @Size(min = 6, max = 60, message = "A senha deve ter entre 6 e 60 caracteres")
        String senha,
        @NotBlank(message = "O CPF deve ser informado")
        @Pattern(regexp = "\\d{11}", message = "O CPF deve ter 11 dígitos, sem pontos e traço")
        String cpf,
        @NotBlank(message = "O telefone deve ser informado")
        @Pattern(regexp = "\\d{10,11}", message = "O telefone deve ter 10 ou 11 dígitos, com DDD")
        String telefone,
        @NotNull(message = "A data de nascimento deve ser informada")
        @Past(message = "A data de nascimento deve estar no passado")
        LocalDate dataNascimento,
        @NotNull(message = "O endereço deve ser informado")
        @Valid
        EnderecoDTO endereco) {
}
