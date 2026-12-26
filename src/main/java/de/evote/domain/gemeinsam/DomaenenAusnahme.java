package de.evote.domain.gemeinsam;

public class DomaenenAusnahme extends IllegalStateException {
    public DomaenenAusnahme(String nachricht) { super(nachricht); }
}
