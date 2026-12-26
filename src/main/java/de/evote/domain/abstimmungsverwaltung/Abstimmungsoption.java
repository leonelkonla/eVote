package de.evote.domain.abstimmungsverwaltung;

import de.evote.domain.gemeinsam.Pruefung;

public final class Abstimmungsoption {
    private final String id;
    private final String text;
    public Abstimmungsoption(String id, String text) {
        this.id = Pruefung.text(id, "Options-ID");
        this.text = Pruefung.text(text, "Optionstext");
        if (this.text.length() > 200) {
            throw new IllegalArgumentException("Optionstext ist zu lang");
        }
    }
    public String id() { return id; }
    public String text() { return text; }
}
