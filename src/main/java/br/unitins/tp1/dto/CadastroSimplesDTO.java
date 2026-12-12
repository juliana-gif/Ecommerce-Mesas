package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroSimplesDTO(
        @NotBlank(message = "O nome deve ser informado")
        @Size(min = 3, max = 80, message = "O nome deve ter entre 3 e 80 caracteres")
        String nome,
        @NotBlank(message = "O email deve ser informado")
        @Email(message = "Informe um email válido")
        String email,
        @NotBlank(message = "A senha deve ser informada")
        @Size(min = 6, max = 60, message = "A senha deve ter entre 6 e 60 caracteres")
        String senha) {
}
