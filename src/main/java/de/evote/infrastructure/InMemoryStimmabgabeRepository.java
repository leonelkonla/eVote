package de.evote.infrastructure;

import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.domain.stimmabgabe.*;
import java.util.*;

/** Enforces one voter/poll pair and stores participation with ballot as one logical step. */
public final class InMemoryStimmabgabeRepository implements StimmabgabeRepository {
    private final Map<String, Teilnahme> teilnahmen = new HashMap<>();
    private final Map<String, List<Stimmzettel>> stimmzettel = new HashMap<>();
    private String schluessel(String b, String a) { return b.length() + ":" + b + a.length() + ":" + a; }
    @Override public synchronized boolean hatTeilgenommen(String buergerId, String abstimmungId) {
        return teilnahmen.containsKey(schluessel(buergerId, abstimmungId));
    }
    @Override public synchronized void speichereAtomar(Teilnahme t, Stimmzettel s) {
        if (!t.abstimmungId().equals(s.abstimmungId())) {
            throw new DomaenenAusnahme("Teilnahme und Stimmzettel gehören nicht zusammen");
        }
        String key = schluessel(t.buergerId(), t.abstimmungId());
        if (teilnahmen.containsKey(key)) { throw new DomaenenAusnahme("Doppelstimme abgelehnt"); }
        if (stimmzettel.values().stream().flatMap(List::stream).anyMatch(b -> b.id().equals(s.id()))) {
            throw new DomaenenAusnahme("Stimmzettel-ID bereits vorhanden");
        }
        // Only memory operations; rollback on any runtime exception.
        teilnahmen.put(key, t);
        try {
            stimmzettel.computeIfAbsent(s.abstimmungId(), ignored -> new ArrayList<>()).add(s);
        } catch (RuntimeException e) {
            teilnahmen.remove(key);
            throw e;
        }
    }
    @Override public synchronized List<Stimmzettel> ladeStimmzettel(String abstimmungId) {
        return List.copyOf(stimmzettel.getOrDefault(abstimmungId, List.of()));
    }
    @Override public synchronized long anzahlTeilnahmen(String abstimmungId) {
        return teilnahmen.values().stream().filter(t -> t.abstimmungId().equals(abstimmungId)).count();
    }
}
