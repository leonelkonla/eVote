package de.evote.application;

public class StimmabgabeAbgelehntException extends RuntimeException {

    public StimmabgabeAbgelehntException(String grund) {
        super("Stimmabgabe abgelehnt: " + grund);
    }
}
