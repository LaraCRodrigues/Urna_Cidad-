package br.unijorge.urna.model;

/** Abstração de candidato (fictício). Subclasses definem o cargo (polimorfismo). */
public abstract class Candidato {
    private final String numero;
    private final String nome;
    private final String partido;

    protected Candidato(String numero, String nome, String partido) {
        this.numero = numero;
        this.nome = nome;
        this.partido = partido;
    }

    public String getNumero() { return numero; }
    public String getNome() { return nome; }
    public String getPartido() { return partido; }

    public abstract Cargo getCargo();

    /** Texto auxiliar exibido na tela da urna; pode ser sobrescrito. */
    public String getDescricao() { return getCargo().getTitulo() + " - " + nome; }
}
