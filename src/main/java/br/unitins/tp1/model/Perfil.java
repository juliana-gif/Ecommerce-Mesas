package br.unitins.tp1.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;

import jakarta.ws.rs.BadRequestException;

@JsonFormat(shape = Shape.OBJECT)
public enum Perfil {
    ADM(1, "Administrador"),
    CLIENTE(2, "Cliente");

    private final int id;
    private final String nome;

    Perfil(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public static Perfil fromId(int id) {
        for (Perfil perfil : Perfil.values()) {
            if (perfil.getId() == id) {
                return perfil;
            }
        }
        throw new BadRequestException("Perfil inválido: " + id);
    }
}
