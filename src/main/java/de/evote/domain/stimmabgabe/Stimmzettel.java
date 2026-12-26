package de.evote.domain.stimmabgabe;

import de.evote.domain.gemeinsam.Pruefung;

/** Intentionally does not store a voter ID; linkage via timing may still be possible. */
public record Stimmzettel(String id, String abstimmungId, String optionId) {
    public Stimmzettel {
        id = Pruefung.text(id, "Stimmzettel-ID");
        abstimmungId = Pruefung.text(abstimmungId, "Abstimmungs-ID");
        optionId = Pruefung.text(optionId, "Options-ID");
    }
}
