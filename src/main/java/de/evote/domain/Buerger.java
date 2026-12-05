package de.evote.domain;

public final class Buerger extends Nutzer {
    public Buerger(String id, String email, String passwortHash, boolean emailVerifiziert) {
        super(id, email, passwortHash, emailVerifiziert);
    }
}
