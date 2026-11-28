package br.unijorge.urna.persistencia;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;

/** Testa o acesso ao Firebase contra um servidor HTTP falso local (não precisa de internet). */
class FirebaseTest {

    @Test
    void enviaDocumentoComIdELePaginasDeResposta() throws Exception {
        List<String> requisicoes = new CopyOnWriteArrayList<>();
        List<String> corpos = new CopyOnWriteArrayList<>();

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/votos", ex -> {
            String uri = ex.getRequestURI().toString();
            requisicoes.add(ex.getRequestMethod() + " " + uri);
            int status = 200;
            String resposta;
            if (ex.getRequestMethod().equals("POST")) {
                corpos.add(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                if (uri.contains("documentId=duplicado")) status = 409;
                resposta = "{}";
            } else if (uri.contains("pageToken=p2")) {
                // formato "bonito" (com espaços e quebras de linha), como o Firestore costuma devolver
                resposta = """
                        {
                          "documents": [
                            {
                              "name": "projects/x/databases/(default)/documents/votos/id-2",
                              "fields": {
                                "cargo": { "stringValue": "MAJORITARIO" },
                                "tipo": {
                                  "stringValue": "BRANCO"
                                },
                                "numero": { "stringValue": "" }
                              },
                              "createTime": "2026-11-26T12:00:05Z"
                            }
                          ]
                        }""";
            } else {
                resposta = "{\"documents\":[{\"name\":\"projects/x/databases/(default)/documents/votos/id-1\","
                        + "\"fields\":{\"cargo\":{\"stringValue\":\"PROPORCIONAL\"},"
                        + "\"numero\":{\"stringValue\":\"12345\"}}}],\"nextPageToken\":\"p2\"}";
            }
            byte[] bytes = resposta.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, bytes.length);
            ex.getResponseBody().write(bytes);
            ex.close();
        });
        server.start();
        try {
            Firebase firebase = new Firebase("http://127.0.0.1:" + server.getAddress().getPort(), "CHAVE", true);

            Map<String, String> campos = new LinkedHashMap<>();
            campos.put("cargo", "PROPORCIONAL");
            campos.put("serie", "1º ano \"A\"");
            firebase.enviar(new Documento("votos", "abc", campos));
            assertTrue(requisicoes.get(0).startsWith("POST /votos?documentId=abc&key=CHAVE"));
            assertTrue(corpos.get(0).contains("\"cargo\":{\"stringValue\":\"PROPORCIONAL\"}"));
            assertTrue(corpos.get(0).contains("1º ano \\\"A\\\""));

            // id já existente (409) conta como enviado: o reenvio é seguro
            firebase.enviar(new Documento("votos", "duplicado", campos));

            List<Documento> lidos = firebase.listar("votos");
            assertEquals(2, lidos.size());
            assertEquals("id-1", lidos.get(0).getId());
            assertEquals("12345", lidos.get(0).get("numero"));
            assertEquals("id-2", lidos.get(1).getId());
            assertEquals("BRANCO", lidos.get(1).get("tipo"));
            assertEquals("", lidos.get(1).get("numero"));
            assertTrue(lidos.get(1).isEnviado());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void erroDoServidorViraExcecao() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/votos", ex -> {
            byte[] b = "{\"error\":{\"status\":\"PERMISSION_DENIED\"}}".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(403, b.length);
            ex.getResponseBody().write(b);
            ex.close();
        });
        server.start();
        try {
            Firebase firebase = new Firebase("http://127.0.0.1:" + server.getAddress().getPort(), "K", true);
            assertThrows(IOException.class, () -> firebase.enviar(new Documento("votos", "x", Map.of("a", "b"))));
            assertThrows(IOException.class, () -> firebase.listar("votos"));
        } finally {
            server.stop(0);
        }
    }
}
