package de.evote.domain;

import java.util.List;

// Port: Teilnahme und Stimmzettel werden gemeinsam gespeichert (Übungsblatt 3, Event Storming)
public interface StimmabgabeRepository {

    boolean hatTeilgenommen(String buergerId, String abstimmungId);

    // Wirft IllegalStateException, wenn der Bürger bereits teilgenommen hat (FA-05)
    void speichern(Teilnahme teilnahme, Stimmzettel stimmzettel);

    List<Stimmzettel> findeStimmzettel(String abstimmungId);
}
