package de.evote.domain.nutzerverwaltung;

import de.evote.domain.gemeinsam.Pruefung;
import java.util.Objects;

public abstract class Nutzer {
    private final String id;
    private final EmailAdresse email;
    private final String passwortHash;
    private boolean emailVerifiziert;

    protected Nutzer(String id, EmailAdresse email, String passwortHash, boolean verifiziert) {
        this.id = Pruefung.text(id, "Nutzer-ID");
        this.email = Objects.requireNonNull(email);
        this.passwortHash = Pruefung.text(passwortHash, "Passwort-Hash");
        this.emailVerifiziert = verifiziert;
    }
    public String id() { return id; }
    public EmailAdresse email() { return email; }
    public String passwortHash() { return passwortHash; }
    public boolean istEmailVerifiziert() { return emailVerifiziert; }
    /** Only callable via a trusted verification process (demo: simulated). */
    public void bestaetigeEmail() { emailVerifiziert = true; }
}
