package br.unijorge.urna;

import br.unijorge.urna.persistencia.*;
import br.unijorge.urna.service.*;
import br.unijorge.urna.ui.UrnaFrame;
import java.io.IOException;
import java.nio.file.*;
import java.util.Properties;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        Properties cfg = lerConfig();
        String projectId = cfg.getProperty("firebase.projectId", "").trim();
        String apiKey = cfg.getProperty("firebase.apiKey", "").trim();
        String senha = cfg.getProperty("mesario.senha", "1234");
        boolean exigirLiberacao = Boolean.parseBoolean(cfg.getProperty("mesario.exigirLiberacao", "true").trim());
        boolean telaCheia = Boolean.parseBoolean(cfg.getProperty("ui.telaCheia", "false").trim());
        int tempoFim = Integer.parseInt(cfg.getProperty("ui.tempoFimSegundos", "8").trim());

        // Sem projectId/apiKey, o Firebase fica desligado e tudo é salvo só no arquivo local
        Firebase firebase = (projectId.isEmpty() || apiKey.isEmpty()) ? null : new Firebase(projectId, apiKey);
        Armazenamento armazenamento = new Armazenamento(new ArquivoLocal(Path.of("dados-urna.csv")), firebase);

        UrnaService urna = new UrnaService(new Catalogo(), armazenamento, exigirLiberacao);
        QuestionarioService questionarios = new QuestionarioService(armazenamento);

        SwingUtilities.invokeLater(() -> { // toda a interface Swing deve ser criada na thread de eventos (EDT)
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignorada) { }
            UrnaFrame frame = new UrnaFrame(urna, questionarios, armazenamento, senha, tempoFim);
            frame.setVisible(true);
            if (telaCheia) frame.alternarTelaCheia();
        });
    }

    private static Properties lerConfig() {
        Properties p = new Properties();
        Path arquivo = Path.of("config.properties");
        if (Files.exists(arquivo)) {
            try (var in = Files.newBufferedReader(arquivo)) {
                p.load(in);
            } catch (IOException e) {
                System.err.println("Não foi possível ler config.properties: " + e.getMessage());
            }
        }
        return p;
    }
}
