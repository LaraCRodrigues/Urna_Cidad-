package br.unijorge.urna.service;

import br.unijorge.urna.model.*;
import br.unijorge.urna.persistencia.*;
import java.util.*;

/** Regras da urna. Não conhece o Swing: a tela só chama estes métodos. */
public class UrnaService {
    /** AGUARDANDO = bloqueada até o mesário liberar; VOTANDO = eleitor votando; FINALIZADO = tela de FIM. */
    public enum Estado { AGUARDANDO, VOTANDO, FINALIZADO }

    private final Catalogo catalogo;
    private final Armazenamento armazenamento;
    private final boolean exigeLiberacao;
    private final Cargo[] etapas = { Cargo.PROPORCIONAL, Cargo.MAJORITARIO };

    private int etapa;
    private final StringBuilder digitos = new StringBuilder();
    private boolean branco;
    private final List<Voto> votosDoEleitor = new ArrayList<>();
    private Estado estado;

    public UrnaService(Catalogo catalogo, Armazenamento armazenamento, boolean exigeLiberacao) {
        this.catalogo = catalogo;
        this.armazenamento = armazenamento;
        this.exigeLiberacao = exigeLiberacao;
        this.estado = estadoInicial();
    }

    private Estado estadoInicial() { return exigeLiberacao ? Estado.AGUARDANDO : Estado.VOTANDO; }

    public Estado getEstado() { return estado; }
    public Cargo getCargoAtual() { return etapas[Math.min(etapa, etapas.length - 1)]; }
    public String getDigitos() { return digitos.toString(); }
    public boolean isBranco() { return branco; }
    public boolean numeroCompleto() { return digitos.length() == getCargoAtual().getDigitos(); }

    /** Candidato do número digitado (vazio se o número está incompleto ou não existe). */
    public Optional<Candidato> getCandidatoAtual() {
        if (!numeroCompleto()) return Optional.empty();
        return catalogo.buscar(getCargoAtual(), digitos.toString());
    }

    public boolean isNulo() { return numeroCompleto() && getCandidatoAtual().isEmpty(); }

    /** Chamado pelo mesário: destrava a urna para o próximo eleitor. */
    public boolean liberar() {
        if (estado != Estado.AGUARDANDO) return false;
        estado = Estado.VOTANDO;
        return true;
    }

    public void digitar(char d) {
        if (estado != Estado.VOTANDO || branco || !Character.isDigit(d) || numeroCompleto()) return;
        digitos.append(d);
    }

    public void corrige() {
        if (estado != Estado.VOTANDO) return;
        digitos.setLength(0);
        branco = false;
    }

    /** Branco só é permitido se nenhum dígito foi digitado (como na urna real). */
    public void branco() {
        if (estado != Estado.VOTANDO || digitos.length() > 0) return;
        branco = true;
    }

    /** Confirma o voto da etapa atual. Devolve false se ainda faltam dígitos. */
    public boolean confirma() throws Exception {
        if (estado != Estado.VOTANDO) return false;
        Cargo cargo = getCargoAtual();

        if (branco) {
            votosDoEleitor.add(Voto.branco(cargo));
        } else if (numeroCompleto()) {
            votosDoEleitor.add(getCandidatoAtual().isPresent()
                    ? Voto.nominal(cargo, digitos.toString())
                    : Voto.nulo(cargo, digitos.toString()));
        } else {
            return false;
        }

        digitos.setLength(0);
        branco = false;
        etapa++;

        if (etapa >= etapas.length) { // votou nos dois cargos: grava tudo
            estado = Estado.FINALIZADO;
            for (Voto v : votosDoEleitor) armazenamento.salvar(v.paraDocumento());
        }
        return true;
    }

    /** Prepara a urna para o próximo eleitor. */
    public void reiniciar() {
        etapa = 0;
        digitos.setLength(0);
        branco = false;
        votosDoEleitor.clear();
        estado = estadoInicial();
    }

    /** Conta os votos por cargo. Pode acessar a internet: chamar fora da thread da tela. */
    public Map<Cargo, Map<String, Long>> apurar() throws Exception {
        Map<Cargo, Map<String, Long>> res = new EnumMap<>(Cargo.class);
        for (Cargo c : Cargo.values()) res.put(c, new TreeMap<>());
        for (Documento d : armazenamento.listar("votos")) {
            Voto v = Voto.deDocumento(d);
            String chave = switch (v.getTipo()) {
                case BRANCO -> "BRANCO";
                case NULO -> "NULO";
                case NOMINAL -> v.getNumero() + " - "
                        + catalogo.buscar(v.getCargo(), v.getNumero()).map(Candidato::getNome).orElse("?");
            };
            res.get(v.getCargo()).merge(chave, 1L, Long::sum);
        }
        return res;
    }

    /** Texto da apuração, pronto para mostrar ao mesário. */
    public String relatorioApuracao() throws Exception {
        Map<Cargo, Map<String, Long>> res = apurar();
        StringBuilder sb = new StringBuilder("Fonte dos dados: ").append(armazenamento.getFonte()).append("\n\n");
        long eleitores = res.get(Cargo.PROPORCIONAL).values().stream().mapToLong(Long::longValue).sum();
        sb.append("Eleitores que votaram: ").append(eleitores).append("\n\n");
        for (Cargo c : Cargo.values()) {
            sb.append(c.getTitulo()).append('\n');
            if (res.get(c).isEmpty()) sb.append("  (sem votos)\n");
            res.get(c).forEach((k, v) -> sb.append("  ").append(k).append(": ").append(v).append('\n'));
            sb.append('\n');
        }
        return sb.toString();
    }
}
