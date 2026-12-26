package de.evote.domain.stimmabgabe;

import java.util.List;

public interface StimmabgabeRepository {
    boolean hatTeilgenommen(String buergerId, String abstimmungId);
    /** Must be atomic: either store both records or none, reject duplicate (voter,poll). */
    void speichereAtomar(Teilnahme teilnahme, Stimmzettel stimmzettel);
    List<Stimmzettel> ladeStimmzettel(String abstimmungId);
    long anzahlTeilnahmen(String abstimmungId);
}
