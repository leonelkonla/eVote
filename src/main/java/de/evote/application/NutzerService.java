package de.evote.application;

import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.domain.gemeinsam.TransaktionsGrenze;
import de.evote.domain.nutzerverwaltung.*;
import java.util.Objects;

/** Email confirmation is a trusted demo operation, not a real email-token workflow. */
public final class NutzerService {
    private final NutzerRepository repository;
    private final PasswortHashDienst hashing;
    private final TransaktionsGrenze transaktion;

    public NutzerService(NutzerRepository repository, PasswortHashDienst hashing,
                         TransaktionsGrenze transaktion) {
        this.repository = Objects.requireNonNull(repository);
        this.hashing = Objects.requireNonNull(hashing);
        this.transaktion = Objects.requireNonNull(transaktion);
    }
    public Buerger registriereBuerger(String id, String email, String passwort) {
        EmailAdresse adresse = new EmailAdresse(email);
        return transaktion.ausfuehren(() -> {
            if (repository.findeNachEmail(adresse).isPresent()) {
                throw new DomaenenAusnahme("E-Mail ist bereits registriert");
            }
            if (repository.findeNachId(id).isPresent()) {
                throw new DomaenenAusnahme("Nutzer-ID ist bereits vergeben");
            }
            Buerger neu = new Buerger(id, adresse, hashing.hash(passwort));
            repository.speichere(neu);
            return neu;
        });
    }
    public void bestaetigeEmailNachVerifikation(String nutzerId) {
        transaktion.ausfuehren(() -> {
            Nutzer konto = repository.findeNachId(nutzerId)
                .orElseThrow(() -> new DomaenenAusnahme("Nutzer nicht gefunden"));
            konto.bestaetigeEmail();
            repository.speichere(konto);
            return null;
        });
    }
    /** For demos only: production would return a server-issued, validated session. */
    public String authentifiziere(String email, String passwort) {
        Nutzer nutzer = repository.findeNachEmail(new EmailAdresse(email))
            .orElseThrow(() -> new DomaenenAusnahme("Ungültige Zugangsdaten"));
        if (!hashing.stimmtUeberein(passwort, nutzer.passwortHash())) {
            throw new DomaenenAusnahme("Ungültige Zugangsdaten");
        }
        return nutzer.id();
    }
}
