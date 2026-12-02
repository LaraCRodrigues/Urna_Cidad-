package br.unijorge.urna.persistencia;

import static org.junit.jupiter.api.Assertions.*;

import br.unijorge.urna.model.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ArmazenamentoTest {
    /** Firebase falso: guarda em memória e pode simular a queda da internet. */
    static class FirebaseFalso extends Firebase {
        final Map<String, Documento> docs = new LinkedHashMap<>();
        boolean offline;
        FirebaseFalso() { super("http://nao-usado", "k", true); }
        @Override public void enviar(Documento d) throws IOException {
            if (offline) throw new IOException("sem rede");
            docs.put(d.getId(), d);
        }
        @Override public List<Documento> listar(String colecao) throws IOException {
            if (offline) throw new IOException("sem rede");
            return docs.values().stream().filter(d -> d.getColecao().equals(colecao)).toList();
        }
    }

    Path dir;
    FirebaseFalso firebase;
    Armazenamento armazenamento;

    @BeforeEach
    void preparar() throws Exception {
        dir = Files.createTempDirectory("arm");
        firebase = new FirebaseFalso();
        armazenamento = new Armazenamento(new ArquivoLocal(dir.resolve("dados.csv")), firebase, false);
    }

    @Test
    void semInternetFicaPendenteEReenviaDepoisSemDuplicar() throws Exception {
        firebase.offline = true;
        armazenamento.salvar(Voto.nominal(Cargo.PROPORCIONAL, "12345").paraDocumento());
        armazenamento.salvar(Voto.branco(Cargo.MAJORITARIO).paraDocumento());
        armazenamento.sincronizar();
        assertEquals(2, armazenamento.pendentes());
        assertEquals(2, armazenamento.listar("votos").size()); // leitura cai para o arquivo local
        assertTrue(armazenamento.getFonte().startsWith("LOCAL"));

        firebase.offline = false;
        armazenamento.sincronizar();
        armazenamento.sincronizar(); // segunda vez não deve reenviar nada
        assertEquals(0, armazenamento.pendentes());
        assertEquals(2, firebase.docs.size());
        assertEquals(2, armazenamento.listar("votos").size());
        assertTrue(armazenamento.getFonte().startsWith("NUVEM"));
    }

    @Test
    void leituraJuntaNuvemEPendentesDesteComputador() throws Exception {
        firebase.docs.put("outro-pc", new Documento("votos", "outro-pc", Map.of("cargo", "MAJORITARIO")));
        armazenamento.salvar(Voto.nominal(Cargo.MAJORITARIO, "11").paraDocumento()); // ainda pendente
        assertEquals(2, armazenamento.listar("votos").size());
    }

    @Test
    void semFirebaseFuncionaSoLocal() throws Exception {
        Armazenamento local = new Armazenamento(new ArquivoLocal(dir.resolve("so-local.csv")), null, false);
        local.salvar(Voto.nulo(Cargo.PROPORCIONAL, "99999").paraDocumento());
        assertFalse(local.temFirebase());
        assertEquals(0, local.pendentes());
        assertEquals(1, local.listar("votos").size());
    }

    @Test
    void votoVoltaIgualDepoisDeGravadoNoArquivo() throws Exception {
        Voto v = Voto.nominal(Cargo.PROPORCIONAL, "34567");
        Voto b = Voto.branco(Cargo.MAJORITARIO); // número vazio
        armazenamento.salvar(v.paraDocumento());
        armazenamento.salvar(b.paraDocumento());
        List<Documento> docs = armazenamento.listar("votos");
        assertEquals("34567", Voto.deDocumento(docs.get(0)).getNumero());
        assertEquals(TipoVoto.BRANCO, Voto.deDocumento(docs.get(1)).getTipo());
        assertEquals("", Voto.deDocumento(docs.get(1)).getNumero());
    }

    @Test
    void arquivoIgnoraLinhasQuebradas() throws Exception {
        Path p = dir.resolve("quebrado.csv");
        Files.write(p, List.of("lixo sem formato"));
        assertEquals(0, new ArquivoLocal(p).listar("votos").size());
    }
}
