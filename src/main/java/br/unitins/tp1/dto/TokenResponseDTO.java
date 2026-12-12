package br.unitins.tp1.dto;

import java.util.Set;

import br.unitins.tp1.model.Perfil;

public record TokenResponseDTO(
        String token,
        String login,
        Set<Perfil> perfis,
        Long usuarioId) {
}
