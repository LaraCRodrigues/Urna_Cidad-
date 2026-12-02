package br.unijorge.urna.service;

import static org.junit.jupiter.api.Assertions.*;

import br.unijorge.urna.model.*;
import br.unijorge.urna.persistencia.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UrnaServiceTest {
    Armazenamento armazenamento;
    UrnaService urna;

    @BeforeEach
    void preparar() throws Exception {
        Path arquivo = Files.createTempDirectory("urna").resolve("dados.csv");
        armazenamento = new Armazenamento(new ArquivoLocal(arquivo), null); // sem Firebase
        urna = new UrnaService(new Catalogo(), armazenamento, false);
    }

    private void digitar(String n) { for (char c : n.toCharArray()) urna.digitar(c); }

    @Test
    void votoNominalNosDoisCargos() throws Exception {
        digitar("12345");
        assertEquals("Capitã Bytes", urna.getCandidatoAtual().get().getNome());
        assertTrue(urna.confirma());
        assertEquals(Cargo.MAJORITARIO, urna.getCargoAtual());
        digitar("22");
        assertTrue(urna.confirma());
        assertEquals(UrnaService.Estado.FINALIZADO, urna.getEstado());
        assertEquals(2, armazenamento.listar("votos").size());
    }

    @Test
    void numeroIncompletoNaoConfirma() throws Exception {
        digitar("123");
        assertFalse(urna.confirma());
        assertEquals(Cargo.PROPORCIONAL, urna.getCargoAtual());
    }

    @Test
    void numeroInexistenteViraNuloEBrancoFunciona() throws Exception {
        digitar("99999");
        assertTrue(urna.isNulo());
        urna.confirma();
        urna.branco();
        urna.confirma();
        Map<Cargo, Map<String, Long>> res = urna.apurar();
        assertEquals(1L, res.get(Cargo.PROPORCIONAL).get("NULO"));
        assertEquals(1L, res.get(Cargo.MAJORITARIO).get("BRANCO"));
    }

    @Test
    void brancoSoSemDigitos() {
        digitar("1");
        urna.branco();
        assertFalse(urna.isBranco());
        urna.corrige();
        urna.branco();
        assertTrue(urna.isBranco());
    }

    @Test
    void naoAceitaMaisDigitosQueOCargo() {
        digitar("1234567");
        assertEquals("12345", urna.getDigitos());
    }

    @Test
    void bloqueadaAteOMesarioLiberar() throws Exception {
        UrnaService travada = new UrnaService(new Catalogo(), armazenamento, true);
        assertEquals(UrnaService.Estado.AGUARDANDO, travada.getEstado());
        travada.digitar('1');
        assertEquals("", travada.getDigitos());
        assertTrue(travada.liberar());
        travada.digitar('1');
        assertEquals("1", travada.getDigitos());
    }

    @Test
    void reiniciarBloqueiaDeNovo() throws Exception {
        UrnaService travada = new UrnaService(new Catalogo(), armazenamento, true);
        travada.liberar();
        travada.branco(); travada.confirma();
        travada.branco(); travada.confirma();
        assertEquals(UrnaService.Estado.FINALIZADO, travada.getEstado());
        travada.reiniciar();
        assertEquals(UrnaService.Estado.AGUARDANDO, travada.getEstado());
    }

    @Test
    void apuracaoContaPorCargoENumero() throws Exception {
        for (int i = 0; i < 2; i++) {
            digitar("12345"); urna.confirma();
            digitar("11"); urna.confirma();
            urna.reiniciar();
        }
        urna.branco(); urna.confirma();
        digitar("99"); urna.confirma();

        Map<Cargo, Map<String, Long>> res = urna.apurar();
        assertEquals(2L, res.get(Cargo.PROPORCIONAL).get("12345 - Capitã Bytes"));
        assertEquals(1L, res.get(Cargo.PROPORCIONAL).get("BRANCO"));
        assertEquals(2L, res.get(Cargo.MAJORITARIO).get("11 - Ana Pixel"));
        assertEquals(1L, res.get(Cargo.MAJORITARIO).get("NULO"));
        assertTrue(urna.relatorioApuracao().contains("Eleitores que votaram: 3"));
    }
}
