package br.unijorge.urna.service;

import br.unijorge.urna.model.*;
import java.util.*;

/** Candidatos e partidos 100% fictícios, sem relação com pessoas ou legendas reais. */
public class Catalogo {
    private final Map<Cargo, Map<String, Candidato>> candidatos = new EnumMap<>(Cargo.class);

    public Catalogo() {
        for (Cargo c : Cargo.values()) candidatos.put(c, new LinkedHashMap<>());

        add(new CandidatoProporcional("12345", "Capitã Bytes", "Partido do Código Aberto"));
        add(new CandidatoProporcional("23456", "Seu Algoritmo", "Partido da Lógica"));
        add(new CandidatoProporcional("34567", "Dona Nuvem", "Partido Digital Seguro"));
        add(new CandidatoProporcional("45678", "Professor Debug", "Partido da Verdade Verificada"));

        add(new CandidatoMajoritario("11", "Ana Pixel", "Frente Cidadã Digital", "Beto Cache"));
        add(new CandidatoMajoritario("14", "Carlos Loop", "Aliança Pensamento Crítico", "Duda Array"));
        add(new CandidatoMajoritario("33", "Marina Wi-Fi", "Movimento Informação Confiável", "Caio Stack"));
    }

    private void add(Candidato c) { candidatos.get(c.getCargo()).put(c.getNumero(), c); }

    public Optional<Candidato> buscar(Cargo cargo, String numero) {
        return Optional.ofNullable(candidatos.get(cargo).get(numero));
    }

    public Collection<Candidato> listar(Cargo cargo) { return candidatos.get(cargo).values(); }
}
