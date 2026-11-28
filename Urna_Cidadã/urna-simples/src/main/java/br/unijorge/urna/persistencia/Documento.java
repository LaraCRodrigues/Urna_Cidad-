package br.unijorge.urna.persistencia;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Um documento do Firebase: coleção + id + campos de texto.
 * Votos e respostas do questionário são convertidos em Documentos para serem gravados.
 */
public class Documento {
    private final String colecao;
    private final String id;
    private final Map<String, String> campos;
    private boolean enviado; // true = já está no Firebase

    public Documento(String colecao, String id, Map<String, String> campos) {
        this.colecao = colecao;
        this.id = id;
        this.campos = new LinkedHashMap<>(campos);
    }

    public static Documento novo(String colecao, Map<String, String> campos) {
        return new Documento(colecao, UUID.randomUUID().toString(), campos);
    }

    public String getColecao() { return colecao; }
    public String getId() { return id; }
    public Map<String, String> getCampos() { return Collections.unmodifiableMap(campos); }
    public String get(String campo) { return campos.getOrDefault(campo, ""); }
    public boolean isEnviado() { return enviado; }
    public void setEnviado(boolean enviado) { this.enviado = enviado; }
}
