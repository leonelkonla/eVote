package de.evote.application;

public class AbstimmungNichtGefundenException extends RuntimeException {

    public AbstimmungNichtGefundenException(String abstimmungId) {
        super("Abstimmung nicht gefunden: " + abstimmungId);
    }
}
