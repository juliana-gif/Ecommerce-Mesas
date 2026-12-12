package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FornecedorDTO(
        @NotBlank(message = "O nome deve ser informado")
        @Size(min = 2, max = 60, message = "O nome deve ter entre 2 e 60 caracteres.")
        String nome,
        @NotBlank(message = "O CNPJ deve ser informado")
        @Pattern(regexp = "^\\d{14}$", message = "O CNPJ deve conter 14 digitos.")
        String cnpj,
        @NotBlank(message = "O telefone deve ser informado")
        @Pattern(regexp = "^\\d{10,11}$", message = "O telefone deve conter entre 10 e 11 digitos.")
        String telefone,
        @NotBlank(message = "O e-mail deve ser informado")
        @Email(message = "O e-mail informado é inválido")
        String email,
        @NotNull(message = "A marca deve ser informada")
        Long marcaId) {
}