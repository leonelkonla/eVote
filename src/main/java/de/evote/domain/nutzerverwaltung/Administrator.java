package de.evote.domain.nutzerverwaltung;

/** Administrator accounts are provisioned by trusted server setup, not public registration. */
public final class Administrator extends Nutzer {
    public Administrator(String id, EmailAdresse email, String passwortHash) {
        super(id, email, passwortHash, true);
    }
}