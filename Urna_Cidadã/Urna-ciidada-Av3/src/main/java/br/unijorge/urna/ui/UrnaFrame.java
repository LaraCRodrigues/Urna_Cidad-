package br.unijorge.urna.ui;

import br.unijorge.urna.model.*;
import br.unijorge.urna.persistencia.Armazenamento;
import br.unijorge.urna.service.*;
import br.unijorge.urna.service.QuestionarioService.Fase;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.concurrent.Callable;
import javax.swing.*;

/** Janela principal: só desenha a urna e repassa os cliques/teclas para o UrnaService. */
@SuppressWarnings({"serial", "this-escape"})
public class UrnaFrame extends JFrame {
    private static final Color VERDE = new Color(0x2E, 0x9E, 0x4F);
    private static final Color LARANJA = new Color(0xF2, 0x8C, 0x28);

    private final UrnaService urna;
    private final QuestionarioService questionarios;
    private final Armazenamento armazenamento;
    private final String senhaMesario;
    private final int tempoFimSegundos;

    // componentes da tela de votação
    private final JLabel lblCargo = new JLabel(" ");
    private final JLabel[] caixas = new JLabel[5];
    private final JPanel painelDigitos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JLabel lblNome = new JLabel(" ");
    private final JLabel lblPartido = new JLabel(" ");
    private final JLabel lblVice = new JLabel(" ");
    private final JLabel lblAviso = new JLabel(" ");
    private final JLabel lblDica = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel lblStatus = new JLabel(" ");
    private final JPanel conteudo = new JPanel(new CardLayout()); // troca entre as 3 telas

    public UrnaFrame(UrnaService urna, QuestionarioService questionarios, Armazenamento armazenamento,
                     String senhaMesario, int tempoFimSegundos) {
        super("Urna Cidadã - Simulador Educativo");
        this.urna = urna;
        this.questionarios = questionarios;
        this.armazenamento = armazenamento;
        this.senhaMesario = senhaMesario;
        this.tempoFimSegundos = tempoFimSegundos;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));

        conteudo.add(criarTelaAguardando(), "AGUARDANDO");
        conteudo.add(criarTelaVotacao(), "VOTACAO");
        conteudo.add(criarTelaFim(), "FIM");
        conteudo.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 3));

        add(conteudo, BorderLayout.CENTER);
        add(criarTeclado(), BorderLayout.EAST);
        add(lblStatus, BorderLayout.SOUTH);
        setJMenuBar(criarMenu());
        criarAtalhos();

        new Timer(5000, e -> atualizarStatus()).start(); // atualiza a barra de status a cada 5 s

        setSize(960, 620);
        setLocationRelativeTo(null);
        atualizarTela();
        atualizarStatus();
    }

    // ------------------------------------------------------------ telas
    private JPanel criarTelaAguardando() {
        JLabel titulo = new JLabel("AGUARDANDO LIBERAÇÃO DO MESÁRIO", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel como = new JLabel("<html><div style='width:520px'><b>Como votar:</b><ol>"
                + "<li>Digite o número do candidato (VEREADOR: 5 dígitos; PREFEITO: 2 dígitos).</li>"
                + "<li>Confira o nome e o partido na tela.</li>"
                + "<li>CONFIRMA (verde) para votar, CORRIGE (laranja) para refazer ou BRANCO.</li>"
                + "<li>Depois dos dois cargos aparece FIM: seu voto foi registrado.</li></ol>"
                + "Todos os candidatos e partidos são <b>fictícios</b>.</div></html>");
        como.setFont(new Font("SansSerif", Font.PLAIN, 15));

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(8, 8, 8, 8);
        p.add(titulo, c);
        p.add(como, c);
        return p;
    }

    private JPanel criarTelaVotacao() {
        JPanel tela = new JPanel(null); // posições (x, y, largura, altura) definidas à mão
        tela.setBackground(Color.WHITE);
        tela.setPreferredSize(new Dimension(620, 440));

        JLabel seuVoto = new JLabel("SEU VOTO PARA");
        lblCargo.setFont(new Font("SansSerif", Font.BOLD, 30));
        for (int i = 0; i < caixas.length; i++) {
            caixas[i] = new JLabel(" ", SwingConstants.CENTER);
            caixas[i].setPreferredSize(new Dimension(42, 50));
            caixas[i].setFont(new Font("Monospaced", Font.BOLD, 30));
            caixas[i].setBorder(BorderFactory.createLineBorder(Color.BLACK));
        }
        painelDigitos.setOpaque(false);
        for (JLabel l : new JLabel[] { lblNome, lblPartido, lblVice }) l.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lblAviso.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel rodape = new JLabel("<html>Aperte a tecla:<br>VERDE para CONFIRMAR este voto"
                + "<br>LARANJA para CORRIGIR</html>");

        tela.add(seuVoto).setBounds(20, 12, 300, 20);
        tela.add(lblCargo).setBounds(60, 40, 420, 40);
        tela.add(painelDigitos).setBounds(60, 95, 300, 56);
        tela.add(lblNome).setBounds(60, 170, 500, 26);
        tela.add(lblPartido).setBounds(60, 200, 500, 26);
        tela.add(lblVice).setBounds(60, 230, 500, 26);
        tela.add(lblAviso).setBounds(60, 275, 420, 36);
        tela.add(rodape).setBounds(20, 380, 560, 60);

        JPanel centro = new JPanel(new GridBagLayout()); // mantém a tela centralizada (útil em tela cheia)
        centro.setBackground(Color.WHITE);
        centro.add(tela);
        return centro;
    }

    private JPanel criarTelaFim() {
        JLabel fim = new JLabel("FIM", SwingConstants.CENTER);
        fim.setFont(new Font("SansSerif", Font.BOLD, 96));
        lblDica.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblDica.setBorder(BorderFactory.createEmptyBorder(8, 24, 24, 24));

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.add(fim, BorderLayout.CENTER);
        p.add(lblDica, BorderLayout.SOUTH);
        return p;
    }

    // ---------------------------------------------------------- teclado
    private JPanel criarTeclado() {
        JPanel teclado = new JPanel(new GridLayout(5, 3, 8, 8));
        teclado.setBackground(new Color(0x33, 0x33, 0x33));
        teclado.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        teclado.setPreferredSize(new Dimension(260, 0));

        for (int n = 1; n <= 9; n++) teclado.add(botao(String.valueOf(n), Color.BLACK, Color.WHITE, digito(n)));
        teclado.add(new JLabel());
        teclado.add(botao("0", Color.BLACK, Color.WHITE, digito(0)));
        teclado.add(new JLabel());
        teclado.add(botao("BRANCO", Color.WHITE, Color.BLACK, this::acaoBranco));
        teclado.add(botao("CORRIGE", LARANJA, Color.BLACK, this::acaoCorrige));
        teclado.add(botao("CONFIRMA", VERDE, Color.BLACK, this::acaoConfirma));
        return teclado;
    }

    private Runnable digito(int n) { return () -> acaoDigito((char) ('0' + n)); }

    private JButton botao(String texto, Color fundo, Color letra, Runnable acao) {
        JButton b = new JButton(texto);
        b.setBackground(fundo);
        b.setForeground(letra);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusable(false); // Enter não "aperta" o último botão clicado
        b.setFont(new Font("SansSerif", Font.BOLD, texto.length() > 2 ? 11 : 20));
        b.addActionListener(e -> acao.run());
        return b;
    }

    // ------------------------------------------------------------- menu
    private JMenuBar criarMenu() {
        JMenu mesario = new JMenu("Mesário");
        mesario.add(item("Liberar voto (F2)", this::acaoLiberar));
        mesario.add(item("Apuração", () -> comSenha(() -> mostrarEmSegundoPlano(urna::relatorioApuracao, "Apuração"))));
        mesario.add(item("Resultados do questionário",
                () -> comSenha(() -> mostrarEmSegundoPlano(questionarios::relatorio, "Resultados do questionário"))));
        mesario.add(item("Sincronizar com Firebase agora", () -> {
            armazenamento.sincronizarEmSegundoPlano();
            atualizarStatus();
        }));
        mesario.add(item("Tela cheia (F11)", this::alternarTelaCheia));

        JMenu oficina = new JMenu("Oficina");
        oficina.add(item("Questionário: antes da oficina", () -> QuestionarioDialog.abrir(this, Fase.ANTES, questionarios)));
        oficina.add(item("Questionário: depois da oficina", () -> QuestionarioDialog.abrir(this, Fase.DEPOIS, questionarios)));
        oficina.add(item("Dicas contra a desinformação", this::mostrarDicas));

        JMenuBar barra = new JMenuBar();
        barra.add(mesario);
        barra.add(oficina);
        return barra;
    }

    private JMenuItem item(String texto, Runnable acao) {
        JMenuItem i = new JMenuItem(texto);
        i.addActionListener(e -> acao.run());
        return i;
    }

    // ---------------------------------------------------------- atalhos
    /** Key Bindings: ligam teclas do teclado do computador às mesmas ações dos botões. */
    private void criarAtalhos() {
        for (int n = 0; n <= 9; n++) {
            atalho(KeyEvent.VK_0 + n, digito(n));
            atalho(KeyEvent.VK_NUMPAD0 + n, digito(n));
        }
        atalho(KeyEvent.VK_ENTER, this::acaoConfirma);
        atalho(KeyEvent.VK_BACK_SPACE, this::acaoCorrige);
        atalho(KeyEvent.VK_B, this::acaoBranco);
        atalho(KeyEvent.VK_F2, this::acaoLiberar);
        atalho(KeyEvent.VK_F11, this::alternarTelaCheia);
    }

    private void atalho(int tecla, Runnable acao) {
        String nome = "tecla" + tecla;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla, 0), nome);
        getRootPane().getActionMap().put(nome, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { acao.run(); }
        });
    }

    // ----------------------------------------------------------- ações
    private void acaoDigito(char d) { urna.digitar(d); atualizarTela(); }
    private void acaoCorrige() { urna.corrige(); atualizarTela(); }
    private void acaoBranco() { urna.branco(); atualizarTela(); }

    private void acaoConfirma() {
        try {
            if (!urna.confirma()) {
                if (urna.getEstado() == UrnaService.Estado.VOTANDO) Toolkit.getDefaultToolkit().beep();
                return;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao registrar o voto: " + ex.getMessage());
            return;
        }
        if (urna.getEstado() == UrnaService.Estado.FINALIZADO) {
            lblDica.setText("<html><div style='width:560px;text-align:center'><b>Antes de compartilhar:</b><br>"
                    + Dicas.proxima() + "</div></html>");
            Timer t = new Timer(tempoFimSegundos * 1000, e -> { // depois de alguns segundos, volta ao início
                urna.reiniciar();
                atualizarTela();
                atualizarStatus();
            });
            t.setRepeats(false);
            t.start();
        }
        atualizarTela();
    }

    private void acaoLiberar() {
        comSenha(() -> {
            if (urna.liberar()) atualizarTela();
            else JOptionPane.showMessageDialog(this, "A urna não está aguardando liberação.");
        });
    }

    /** Pede a senha do mesário e só executa a ação se estiver correta. */
    private void comSenha(Runnable acao) {
        JPasswordField campo = new JPasswordField(12);
        int r = JOptionPane.showConfirmDialog(this, new Object[] { "Senha do mesário:", campo }, "Mesário",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        if (new String(campo.getPassword()).equals(senhaMesario)) acao.run();
        else JOptionPane.showMessageDialog(this, "Senha incorreta.", "Erro", JOptionPane.ERROR_MESSAGE);
    }

    /** Leituras que usam a internet rodam em outra thread (SwingWorker) para a tela não congelar. */
    private void mostrarEmSegundoPlano(Callable<String> tarefa, String titulo) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception { return tarefa.call(); }

            @Override protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    JTextArea area = new JTextArea(get(), 22, 52);
                    area.setEditable(false);
                    area.setFont(new Font("Monospaced", Font.PLAIN, 13));
                    JOptionPane.showMessageDialog(UrnaFrame.this, new JScrollPane(area), titulo, JOptionPane.PLAIN_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(UrnaFrame.this, "Não foi possível concluir: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void mostrarDicas() {
        StringBuilder sb = new StringBuilder();
        for (String d : Dicas.TODAS) sb.append("• ").append(d).append("\n\n");
        JTextArea area = new JTextArea(sb.toString(), 16, 48);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Dicas contra a desinformação", JOptionPane.PLAIN_MESSAGE);
    }

    /** Alterna entre janela normal e tela cheia (modo quiosque para a oficina). */
    public void alternarTelaCheia() {
        GraphicsDevice tela = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        boolean entrar = tela.getFullScreenWindow() != this;
        if (!entrar) tela.setFullScreenWindow(null);
        dispose();
        setUndecorated(entrar);
        if (entrar) tela.setFullScreenWindow(this);
        setVisible(true);
    }

    // ----------------------------------------------------- atualização
    private void atualizarStatus() {
        if (!armazenamento.temFirebase()) {
            lblStatus.setText("Modo local: Firebase não configurado (dados em dados-urna.csv)");
            return;
        }
        int pendentes = armazenamento.pendentes();
        lblStatus.setText(pendentes == 0 ? "Firebase: tudo sincronizado"
                : "Firebase: " + pendentes + " registro(s) aguardando envio (reenvio automático)");
    }

    /** Redesenha a tela de acordo com o estado atual do UrnaService. */
    private void atualizarTela() {
        ((CardLayout) conteudo.getLayout()).show(conteudo, switch (urna.getEstado()) {
            case AGUARDANDO -> "AGUARDANDO";
            case VOTANDO -> "VOTACAO";
            case FINALIZADO -> "FIM";
        });

        Cargo cargo = urna.getCargoAtual();
        lblCargo.setText(cargo.getTitulo());

        painelDigitos.removeAll();
        String digitos = urna.getDigitos();
        for (int i = 0; i < cargo.getDigitos(); i++) {
            caixas[i].setText(i < digitos.length() ? String.valueOf(digitos.charAt(i)) : " ");
            painelDigitos.add(caixas[i]);
        }
        painelDigitos.revalidate();
        painelDigitos.repaint();

        for (JLabel l : new JLabel[] { lblNome, lblPartido, lblVice, lblAviso }) l.setText(" ");
        if (urna.isBranco()) {
            lblAviso.setText("VOTO EM BRANCO");
        } else if (urna.numeroCompleto()) {
            urna.getCandidatoAtual().ifPresentOrElse(c -> {
                lblNome.setText("Nome: " + c.getNome());
                lblPartido.setText("Partido: " + c.getPartido());
                if (c instanceof CandidatoMajoritario m) lblVice.setText("Vice: " + m.getVice());
            }, () -> {
                lblAviso.setText("VOTO NULO");
                lblNome.setText("NÚMERO ERRADO");
            });
        }
    }
}
