package br.unijorge.urna.service;

import br.unijorge.urna.persistencia.*;
import java.io.IOException;
import java.util.*;

/** Questionário anônimo de percepção (antes e depois da oficina), em escala de 1 a 5. */
public class QuestionarioService {
    public enum Fase { ANTES, DEPOIS }

    public static final List<String> PERGUNTAS = List.of(
            "Eu sei explicar como funciona a votação na urna eletrônica.",
            "Eu me sinto preparado(a) para votar.",
            "Eu consigo identificar uma notícia falsa nas redes sociais.",
            "Eu sei como conferir se uma informação eleitoral é verdadeira antes de compartilhar.",
            "Eu sei reconhecer sinais de conteúdos gerados por inteligência artificial (deepfakes).");
    public static final String PERGUNTA_FINAL = "A oficina me ajudou a entender melhor a votação e a desinformação.";
    public static final List<String> SERIES = List.of("1º ano", "2º ano", "3º ano", "Outro");

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private final Armazenamento armazenamento;

    public QuestionarioService(Armazenamento armazenamento) { this.armazenamento = armazenamento; }

    /** O questionário "depois" tem uma pergunta a mais. */
    public static List<String> perguntas(Fase fase) {
        List<String> l = new ArrayList<>(PERGUNTAS);
        if (fase == Fase.DEPOIS) l.add(PERGUNTA_FINAL);
        return l;
    }

    public void registrar(Fase fase, String serie, List<Integer> notas) throws IOException {
        if (notas.size() != perguntas(fase).size()) throw new IllegalArgumentException("Faltam respostas.");
        for (int n : notas) {
            if (n < 1 || n > 5) throw new IllegalArgumentException("As notas devem estar entre 1 e 5.");
        }
        if (!SERIES.contains(serie)) throw new IllegalArgumentException("Série inválida: " + serie);

        Map<String, String> campos = new LinkedHashMap<>();
        campos.put("fase", fase.name());
        campos.put("serie", serie);
        campos.put("momento", java.time.Instant.now().toString());
        for (int i = 0; i < notas.size(); i++) campos.put("q" + (i + 1), String.valueOf(notas.get(i)));
        armazenamento.salvar(Documento.novo("questionarios", campos));
    }

    /** Média por pergunta antes e depois, e a variação (para o Relatório Final). */
    public String relatorio() throws IOException {
        List<Documento> todas = armazenamento.listar("questionarios");
        StringBuilder sb = new StringBuilder("Fonte dos dados: ").append(armazenamento.getFonte()).append("\n\n");
        Map<Fase, double[]> medias = new EnumMap<>(Fase.class);
        Map<Fase, Integer> totais = new EnumMap<>(Fase.class);

        for (Fase fase : Fase.values()) {
            List<Documento> doGrupo = todas.stream().filter(d -> d.get("fase").equals(fase.name())).toList();
            double[] media = new double[perguntas(fase).size()];
            for (Documento d : doGrupo) {
                for (int i = 0; i < media.length; i++) media[i] += Integer.parseInt(d.get("q" + (i + 1)));
            }
            sb.append(fase == Fase.ANTES ? "ANTES" : "DEPOIS").append(" da oficina (")
              .append(doGrupo.size()).append(" resposta(s))\n");
            for (int i = 0; i < media.length; i++) {
                if (!doGrupo.isEmpty()) media[i] /= doGrupo.size();
                sb.append(String.format(PT_BR, "  P%d: %s%n", i + 1,
                        doGrupo.isEmpty() ? "-" : String.format(PT_BR, "%.2f", media[i])));
            }
            sb.append('\n');
            medias.put(fase, media);
            totais.put(fase, doGrupo.size());
        }

        if (totais.get(Fase.ANTES) > 0 && totais.get(Fase.DEPOIS) > 0) {
            sb.append("Variação (depois - antes)\n");
            for (int i = 0; i < PERGUNTAS.size(); i++) {
                sb.append(String.format(PT_BR, "  P%d: %+.2f%n", i + 1,
                        medias.get(Fase.DEPOIS)[i] - medias.get(Fase.ANTES)[i]));
            }
            sb.append('\n');
        }

        sb.append("Perguntas:\n");
        List<String> todasPerguntas = perguntas(Fase.DEPOIS);
        for (int i = 0; i < todasPerguntas.size(); i++) {
            sb.append("  P").append(i + 1).append(": ").append(todasPerguntas.get(i)).append('\n');
        }
        return sb.toString();
    }
}
