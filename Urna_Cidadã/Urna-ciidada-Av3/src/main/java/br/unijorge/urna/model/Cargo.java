package br.unijorge.urna.model;

/** Cargos disputados. Cada cargo define o título exibido e a quantidade de dígitos do número. */
public enum Cargo {
    PROPORCIONAL("VEREADOR", 5),
    MAJORITARIO("PREFEITO", 2);

    private final String titulo;
    private final int digitos;

    Cargo(String titulo, int digitos) {
        this.titulo = titulo;
        this.digitos = digitos;
    }

    public String getTitulo() { return titulo; }
    public int getDigitos() { return digitos; }
}
