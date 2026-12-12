package br.unitins.tp1.model;

public enum Tamanho {
    PEQUENA (1, "Pequena"),
    MEDIA (2, "Média"),
    GRANDE (3, "Grande");

    private final int id;
    private final String nome;

    Tamanho(int id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
    
}
