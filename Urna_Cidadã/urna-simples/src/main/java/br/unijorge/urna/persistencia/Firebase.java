package br.unijorge.urna.persistencia;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.regex.*;

/**
 * Acesso ao Cloud Firestore pela API REST (HTTP), sem bibliotecas externas.
 * Todos os campos são texto ("stringValue"), o que deixa o envio e a leitura bem simples.
 */
public class Firebase {
    private static final Duration TIMEOUT = Duration.ofSeconds(4);
    // "campo": { "stringValue": "valor" }
    private static final Pattern CAMPO = Pattern.compile(
            "\"(\\w+)\"\\s*:\\s*\\{\\s*\"stringValue\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"\\s*\\}");
    // o id do documento é o último pedaço do caminho "projects/.../documents/votos/ID"
    private static final Pattern ID = Pattern.compile("^\\s*\"[^\"]*/([^\"/]+)\"");
    private static final Pattern PROXIMA_PAGINA = Pattern.compile("\"nextPageToken\"\\s*:\\s*\"([^\"]+)\"");

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final String base;
    private final String chave;

    public Firebase(String projectId, String apiKey) {
        this("https://firestore.googleapis.com/v1/projects/" + projectId + "/databases/(default)/documents",
                apiKey, true);
    }

    /** Usado nos testes para apontar para um servidor falso. */
    Firebase(String urlBase, String apiKey, boolean teste) {
        this.base = urlBase;
        this.chave = apiKey;
    }

    /** Envia um documento. Se o id já existir (HTTP 409), considera enviado: reenviar nunca duplica. */
    public void enviar(Documento d) throws IOException, InterruptedException {
        StringBuilder json = new StringBuilder("{\"fields\":{");
        for (Map.Entry<String, String> e : d.getCampos().entrySet()) {
            if (json.charAt(json.length() - 1) != '{') json.append(',');
            json.append('"').append(escapar(e.getKey())).append("\":{\"stringValue\":\"")
                .append(escapar(e.getValue())).append("\"}");
        }
        json.append("}}");

        String url = base + "/" + d.getColecao() + "?documentId=" + codificar(d.getId()) + "&key=" + codificar(chave);
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT)
                .header("Content-Type", "application/json; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString(), StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() != 409) verificar(resp);
    }

    /** Lê todos os documentos de uma coleção (o Firestore devolve no máximo 300 por página). */
    public List<Documento> listar(String colecao) throws IOException, InterruptedException {
        List<Documento> todos = new ArrayList<>();
        String token = null;
        do {
            String url = base + "/" + colecao + "?pageSize=300&key=" + codificar(chave)
                    + (token == null ? "" : "&pageToken=" + codificar(token));
            HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).GET().build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            verificar(resp);
            String corpo = resp.body();

            // cada documento começa em "name": ... ; a parte 0 é só o início do JSON
            String[] partes = corpo.split("\"name\"\\s*:");
            for (int i = 1; i < partes.length; i++) {
                Matcher id = ID.matcher(partes[i]);
                if (!id.find()) continue;
                Map<String, String> campos = new LinkedHashMap<>();
                Matcher c = CAMPO.matcher(partes[i]);
                while (c.find()) campos.put(c.group(1), desescapar(c.group(2)));
                Documento d = new Documento(colecao, id.group(1), campos);
                d.setEnviado(true);
                todos.add(d);
            }
            Matcher prox = PROXIMA_PAGINA.matcher(corpo);
            token = prox.find() ? prox.group(1) : null;
        } while (token != null);
        return todos;
    }

    private static void verificar(HttpResponse<String> resp) throws IOException {
        if (resp.statusCode() / 100 != 2) {
            String corpo = resp.body() == null ? "" : resp.body();
            throw new IOException("Firebase respondeu " + resp.statusCode()
                    + (corpo.length() > 150 ? ": " + corpo.substring(0, 150) + "..." : ": " + corpo));
        }
    }

    private static String codificar(String t) { return URLEncoder.encode(t, StandardCharsets.UTF_8); }

    private static String escapar(String t) {
        return t.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }

    private static String desescapar(String s) {
        Matcher m = Pattern.compile("\\\\(u[0-9a-fA-F]{4}|.)").matcher(s);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String e = m.group(1);
            String r = e.length() == 5 ? String.valueOf((char) Integer.parseInt(e.substring(1), 16))
                    : e.equals("n") ? " " : e;
            m.appendReplacement(sb, Matcher.quoteReplacement(r));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
