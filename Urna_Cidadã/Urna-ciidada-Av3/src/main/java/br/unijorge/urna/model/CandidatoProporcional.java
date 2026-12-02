package br.unijorge.urna.model;

public class CandidatoProporcional extends Candidato {
    public CandidatoProporcional(String numero, String nome, String partido) {
        super(numero, nome, partido);
    }

    @Override
    public Cargo getCargo() { return Cargo.PROPORCIONAL; }
}
