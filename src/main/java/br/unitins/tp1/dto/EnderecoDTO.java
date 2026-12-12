package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoDTO(
        @NotBlank(message = "O logradouro deve ser informado")
        @Size(max = 100, message = "O logradouro deve ter no máximo 100 caracteres")
        String logradouro,
        @NotBlank(message = "O número deve ser informado")
        @Size(max = 10, message = "O número deve ter no máximo 10 caracteres")
        String numero,
        @Size(max = 60, message = "O complemento deve ter no máximo 60 caracteres")
        String complemento,
        @NotBlank(message = "O bairro deve ser informado")
        @Size(max = 60, message = "O bairro deve ter no máximo 60 caracteres")
        String bairro,
        @NotBlank(message = "A cidade deve ser informada")
        @Size(max = 60, message = "A cidade deve ter no máximo 60 caracteres")
        String cidade,
        @NotBlank(message = "O estado deve ser informado")
        @Pattern(regexp = "[A-Z]{2}", message = "O estado deve ser a sigla com 2 letras maiúsculas, ex: TO")
        String estado,
        @NotBlank(message = "O CEP deve ser informado")
        @Pattern(regexp = "\\d{8}", message = "O CEP deve ter 8 dígitos, sem traço")
        String cep) {
}
