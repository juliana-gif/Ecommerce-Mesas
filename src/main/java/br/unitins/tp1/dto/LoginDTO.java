package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginDTO(
        @NotBlank(message = "O login deve ser informado")
        String login,
        @NotBlank(message = "A senha deve ser informada")
        String senha) {
}
