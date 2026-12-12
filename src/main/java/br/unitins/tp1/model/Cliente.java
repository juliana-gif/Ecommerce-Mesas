package br.unitins.tp1.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;

// Cliente do e-commerce. Herda nome, telefone e email de Pessoa (heranca JOINED).
// No cadastro simples, cpf e dataNascimento ficam vazios e podem ser completados depois.
@Entity
public class Cliente extends Pessoa {

    @Column(unique = true, length = 11)
    private String cpf;

    private LocalDate dataNascimento;

    // Lista de desejos: N:N entre cliente e mesa (Set, para a mesma mesa não entrar duas vezes)
    @ManyToMany
    @JoinTable(
        name = "lista_desejo",
        joinColumns = @JoinColumn(name = "cliente_id"),
        inverseJoinColumns = @JoinColumn(name = "mesa_id")
    )
    private Set<Mesa> listaDesejos = new HashSet<>();

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public Set<Mesa> getListaDesejos() {
        return listaDesejos;
    }

    public void setListaDesejos(Set<Mesa> listaDesejos) {
        this.listaDesejos = listaDesejos;
    }
}
