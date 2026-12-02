package br.unijorge.urna.persistencia;

import java.io.IOException;
import java.util.*;

public class Armazenamento {
    private final ArquivoLocal local;
    private final Firebase firebase;
    private final boolean automatico;
    private final Object trava = new Object();
    private volatile String fonte = "LOCAL";

    public Armazenamento(ArquivoLocal local, Firebase firebase) { this(local, firebase, true); }

    public Armazenamento(ArquivoLocal local, Firebase firebase, boolean automatico) {
        this.local = local;
        this.firebase = firebase;
        this.automatico = automatico;
        if (firebase != null && automatico) {
            Timer timer = new Timer("sync-firebase", true);
            timer.schedule(new TimerTask() {
                @Override public void run() { sincronizar(); }
            }, 20_000, 20_000);
        }
    }

    public boolean temFirebase() { return firebase != null; }
    public String getFonte() { return fonte; }

    public void salvar(Documento d) throws IOException {
        local.salvar(d);
        if (firebase != null && automatico) sincronizarEmSegundoPlano();
    }

    public int pendentes() {
        try {
            return firebase == null ? 0 : local.pendentes().size();
        } catch (IOException e) {
            return -1;
        }
    }

    public void sincronizarEmSegundoPlano() {
        Thread t = new Thread(this::sincronizar, "sync-firebase");
        t.setDaemon(true);
        t.start();
    }

    public void sincronizar() {
        if (firebase == null) return;
        synchronized (trava) {
            try {
                for (Documento d : local.pendentes()) {
                    firebase.enviar(d);
                    local.marcarEnviado(d.getId());
                }
            } catch (Exception e) {
                System.err.println("[Firebase] Envio adiado: " + e.getMessage());
            }
        }
    }

    /** Com Firebase: dados de todos os computadores. Sem Firebase (ou se ele falhar): só o arquivo local. */
    public List<Documento> listar(String colecao) throws IOException {
        if (firebase != null) {
            try {
                Map<String, Documento> todos = new LinkedHashMap<>();
                for (Documento d : firebase.listar(colecao)) todos.put(d.getId(), d);
                for (Documento d : local.pendentes()) { // o que ainda não subiu também conta
                    if (d.getColecao().equals(colecao)) todos.putIfAbsent(d.getId(), d);
                }
                fonte = "NUVEM (Firebase), todos os computadores";
                return new ArrayList<>(todos.values());
            } catch (Exception e) {
                fonte = "LOCAL (Firebase indisponível: só este computador)";
                return local.listar(colecao);
            }
        }
        fonte = "LOCAL (Firebase não configurado)";
        return local.listar(colecao);
    }
}
