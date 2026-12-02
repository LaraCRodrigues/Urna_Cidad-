package br.unijorge.urna.persistencia;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/**
 * Arquivo de texto local. Cada linha é um documento:
 * colecao;id;enviado;campo=valor|campo=valor
 */
public class ArquivoLocal {
    private final Path arquivo;

    public ArquivoLocal(Path arquivo) { this.arquivo = arquivo; }

    public synchronized void salvar(Documento d) throws IOException {
        Files.writeString(arquivo, paraLinha(d) + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public synchronized List<Documento> listar(String colecao) throws IOException {
        return lerTodos().stream().filter(d -> d.getColecao().equals(colecao)).toList();
    }

    /** Documentos que ainda não foram enviados ao Firebase. */
    public synchronized List<Documento> pendentes() throws IOException {
        return lerTodos().stream().filter(d -> !d.isEnviado()).toList();
    }

    public synchronized void marcarEnviado(String id) throws IOException {
        List<Documento> todos = lerTodos();
        for (Documento d : todos) {
            if (d.getId().equals(id)) d.setEnviado(true);
        }
        Files.write(arquivo, todos.stream().map(ArquivoLocal::paraLinha).toList());
    }

    private List<Documento> lerTodos() throws IOException {
        List<Documento> todos = new ArrayList<>();
        if (!Files.exists(arquivo)) return todos;
        for (String linha : Files.readAllLines(arquivo)) {
            try {
                todos.add(deLinha(linha));
            } catch (RuntimeException e) {
                System.err.println("Linha ignorada: " + linha);
            }
        }
        return todos;
    }

    private static String paraLinha(Documento d) {
        StringBuilder campos = new StringBuilder();
        for (Map.Entry<String, String> e : d.getCampos().entrySet()) {
            if (campos.length() > 0) campos.append('|');
            campos.append(limpar(e.getKey())).append('=').append(limpar(e.getValue()));
        }
        return d.getColecao() + ";" + d.getId() + ";" + d.isEnviado() + ";" + campos;
    }

    private static Documento deLinha(String linha) {
        String[] p = linha.split(";", 4);
        if (p.length < 4) throw new IllegalArgumentException("linha inválida");
        Map<String, String> campos = new LinkedHashMap<>();
        for (String par : p[3].split("\\|")) {
            int i = par.indexOf('=');
            if (i > 0) campos.put(par.substring(0, i), par.substring(i + 1));
        }
        Documento d = new Documento(p[0], p[1], campos);
        d.setEnviado(Boolean.parseBoolean(p[2]));
        return d;
    }

    /** Remove os caracteres usados como separador, para não quebrar o formato. */
    private static String limpar(String v) { return v.replaceAll("[;|=\\r\\n]", " "); }
}
