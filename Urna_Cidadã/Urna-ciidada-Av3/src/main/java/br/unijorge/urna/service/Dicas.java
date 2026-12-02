package br.unijorge.urna.service;

import java.util.List;

/** Conteúdo educativo exibido na tela de FIM e no menu "Oficina" (desinformação e conteúdos gerados por IA). */
public final class Dicas {
    public static final List<String> TODAS = List.of(
            "Pare e pense antes de compartilhar: conteúdos feitos para causar raiva ou medo são os que mais se espalham.",
            "Confira a fonte: procure a mesma informação em veículos de imprensa conhecidos e em sites oficiais, como o do TSE.",
            "Dúvida sobre o processo eleitoral? Consulte o site oficial da Justiça Eleitoral antes de repassar mensagens de WhatsApp.",
            "Vídeos e áudios podem ser deepfakes: observe sincronia da boca, piscadas, sombras estranhas e voz robótica.",
            "Imagens geradas por IA costumam ter erros em mãos, dentes, textos e reflexos. Desconfie de detalhes que não fazem sentido.",
            "Faça a busca reversa de imagens: uma foto \"nova\" pode ser antiga ou de outro lugar.",
            "Desconfie de mensagens com \"repasse para todos\", sem data, sem autor ou sem link para a fonte.",
            "Checou e era falso? Avise quem enviou. Combater a desinformação também é um ato de cidadania.");

    private static int proxima;

    private Dicas() { }

    /** Devolve uma dica por vez, em rotação. */
    public static synchronized String proxima() {
        String d = TODAS.get(proxima % TODAS.size());
        proxima++;
        return d;
    }
}
