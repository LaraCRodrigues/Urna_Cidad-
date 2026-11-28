package br.unijorge.urna.ui;

import br.unijorge.urna.service.QuestionarioService;
import br.unijorge.urna.service.QuestionarioService.Fase;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** Janela do questionário anônimo (escala de 1 a 5). */
final class QuestionarioDialog {
    private QuestionarioDialog() { }

    static void abrir(Component pai, Fase fase, QuestionarioService servico) {
        List<String> perguntas = QuestionarioService.perguntas(fase);
        JComboBox<String> serie = new JComboBox<>(QuestionarioService.SERIES.toArray(new String[0]));
        List<ButtonGroup> grupos = new ArrayList<>();

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(new JLabel("<html><b>Questionário (" + (fase == Fase.ANTES ? "antes" : "depois") + " da oficina)</b>"
                + "<br>Anônimo. 1 = discordo totalmente ... 5 = concordo totalmente</html>"));
        p.add(new JLabel("Série:"));
        serie.setMaximumSize(new Dimension(200, 28));
        serie.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(serie);

        for (int i = 0; i < perguntas.size(); i++) {
            JLabel texto = new JLabel("<html>" + (i + 1) + ". " + perguntas.get(i) + "</html>");
            texto.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(Box.createVerticalStrut(10));
            p.add(texto);

            JPanel linha = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            linha.setAlignmentX(Component.LEFT_ALIGNMENT);
            ButtonGroup grupo = new ButtonGroup();
            for (int n = 1; n <= 5; n++) {
                JRadioButton rb = new JRadioButton(String.valueOf(n));
                rb.setActionCommand(String.valueOf(n));
                grupo.add(rb);
                linha.add(rb);
            }
            grupos.add(grupo);
            p.add(linha);
        }

        JScrollPane rolagem = new JScrollPane(p);
        rolagem.setPreferredSize(new Dimension(560, 430));

        while (true) {
            int r = JOptionPane.showConfirmDialog(pai, rolagem, "Questionário",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return;

            List<Integer> notas = new ArrayList<>();
            for (ButtonGroup g : grupos) {
                if (g.getSelection() != null) notas.add(Integer.valueOf(g.getSelection().getActionCommand()));
            }
            if (notas.size() < grupos.size()) {
                JOptionPane.showMessageDialog(pai, "Responda todas as perguntas.");
                continue; // mostra a mesma janela de novo, mantendo o que já foi marcado
            }
            try {
                servico.registrar(fase, (String) serie.getSelectedItem(), notas);
                JOptionPane.showMessageDialog(pai, "Obrigado pela participação!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(pai, "Não foi possível salvar: " + ex.getMessage());
            }
            return;
        }
    }
}
