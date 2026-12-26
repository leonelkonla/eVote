package de.evote.domain.nutzerverwaltung;

public final class Buerger extends Nutzer {
    public Buerger(String id, EmailAdresse email, String passwortHash) {
        super(id, email, passwortHash, false);
    }
}
