package br.unijorge.urna.service;

import static org.junit.jupiter.api.Assertions.*;

import br.unijorge.urna.persistencia.*;
import br.unijorge.urna.service.QuestionarioService.Fase;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class QuestionarioServiceTest {
    private QuestionarioService novo() throws Exception {
        Path arquivo = Files.createTempDirectory("q").resolve("dados.csv");
        return new QuestionarioService(new Armazenamento(new ArquivoLocal(arquivo), null));
    }

    @Test
    void rejeitaRespostasInvalidas() throws Exception {
        QuestionarioService s = novo();
        assertThrows(IllegalArgumentException.class, () -> s.registrar(Fase.ANTES, "1º ano", List.of(1, 2, 3)));
        assertThrows(IllegalArgumentException.class, () -> s.registrar(Fase.ANTES, "1º ano", List.of(1, 2, 3, 4, 6)));
        assertThrows(IllegalArgumentException.class, () -> s.registrar(Fase.ANTES, "7º ano", List.of(1, 2, 3, 4, 5)));
    }

    @Test
    void relatorioCalculaMediasEVariacao() throws Exception {
        QuestionarioService s = novo();
        s.registrar(Fase.ANTES, "3º ano", List.of(2, 2, 2, 2, 2));
        s.registrar(Fase.ANTES, "3º ano", List.of(4, 2, 2, 2, 2));
        s.registrar(Fase.DEPOIS, "3º ano", List.of(5, 4, 4, 4, 4, 5));

        String r = s.relatorio();
        assertTrue(r.contains("ANTES da oficina (2 resposta(s))"));
        assertTrue(r.contains("DEPOIS da oficina (1 resposta(s))"));
        assertTrue(r.contains("P1: 3,00"));  // média antes: (2 + 4) / 2
        assertTrue(r.contains("P1: +2,00")); // 5 - 3
    }
}
