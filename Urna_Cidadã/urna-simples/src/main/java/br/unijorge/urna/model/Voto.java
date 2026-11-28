package br.unijorge.urna.model;

import br.unijorge.urna.persistencia.Documento;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Um voto de um cargo. Anônimo: guarda só cargo, número/tipo, horário e um id aleatório. */
public class Voto {
    private final String id;
    private final Cargo cargo;
    private final TipoVoto tipo;
    private final String numero;
    private final String momento;

    public Voto(String id, Cargo cargo, TipoVoto tipo, String numero, String momento) {
        this.id = id;
        this.cargo = cargo;
        this.tipo = tipo;
        this.numero = numero;
        this.momento = momento;
    }

    public static Voto nominal(Cargo c, String numero) { return novo(c, TipoVoto.NOMINAL, numero); }
    public static Voto branco(Cargo c) { return novo(c, TipoVoto.BRANCO, ""); }
    public static Voto nulo(Cargo c, String numero) { return novo(c, TipoVoto.NULO, numero); }

    private static Voto novo(Cargo c, TipoVoto t, String numero) {
        return new Voto(UUID.randomUUID().toString(), c, t, numero, Instant.now().toString());
    }

    public String getId() { return id; }
    public Cargo getCargo() { return cargo; }
    public TipoVoto getTipo() { return tipo; }
    public String getNumero() { return numero; }
    public String getMomento() { return momento; }

    /** Converte o voto no formato que é gravado no arquivo e no Firebase. */
    public Documento paraDocumento() {
        Map<String, String> campos = new LinkedHashMap<>();
        campos.put("cargo", cargo.name());
        campos.put("tipo", tipo.name());
        campos.put("numero", numero);
        campos.put("momento", momento);
        return new Documento("votos", id, campos);
    }

    public static Voto deDocumento(Documento d) {
        return new Voto(d.getId(), Cargo.valueOf(d.get("cargo")), TipoVoto.valueOf(d.get("tipo")),
                d.get("numero"), d.get("momento"));
    }
}
