package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlterarSenhaDTO(
        @NotBlank(message = "A senha atual deve ser informada")
        String senhaAtual,
        @NotBlank(message = "A nova senha deve ser informada")
        @Size(min = 6, max = 60, message = "A nova senha deve ter entre 6 e 60 caracteres")
        String novaSenha) {
}
