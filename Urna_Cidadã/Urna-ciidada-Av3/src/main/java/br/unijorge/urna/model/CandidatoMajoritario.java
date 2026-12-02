package br.unijorge.urna.model;

public class CandidatoMajoritario extends Candidato {
    private final String vice;

    public CandidatoMajoritario(String numero, String nome, String partido, String vice) {
        super(numero, nome, partido);
        this.vice = vice;
    }

    public String getVice() { return vice; }

    @Override
    public Cargo getCargo() { return Cargo.MAJORITARIO; }

    @Override
    public String getDescricao() { return super.getDescricao() + " (Vice: " + vice + ")"; }
}
