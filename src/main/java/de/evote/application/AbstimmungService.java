package de.evote.application;

import de.evote.domain.abstimmungsverwaltung.*;
import de.evote.domain.ereignisse.*;
import de.evote.domain.gemeinsam.*;
import de.evote.domain.nutzerverwaltung.*;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

public final class AbstimmungService {
    private final NutzerRepository nutzer;
    private final AbstimmungRepository abstimmungen;
    private final TransaktionsGrenze transaktion;
    private final EventPublisher events;
    private final Clock clock;

    public AbstimmungService(NutzerRepository nutzer, AbstimmungRepository abstimmungen,
                            TransaktionsGrenze transaktion, EventPublisher events, Clock clock) {
        this.nutzer = Objects.requireNonNull(nutzer);
        this.abstimmungen = Objects.requireNonNull(abstimmungen);
        this.transaktion = Objects.requireNonNull(transaktion);
        this.events = Objects.requireNonNull(events);
        this.clock = Objects.requireNonNull(clock);
    }
    public Abstimmung erstelleAbstimmung(String administratorId, String id,
                                         String titel, String beschreibung) {
        return transaktion.ausfuehren(() -> {
            pruefeAdministrator(administratorId);
            if (abstimmungen.findeNachId(id).isPresent()) {
                throw new DomaenenAusnahme("Abstimmungs-ID bereits vergeben");
            }
            Abstimmung entwurf = new Abstimmung(id, administratorId, titel, beschreibung);
            abstimmungen.speichere(entwurf);
            return entwurf;
        });
    }
    public void zeitraumFestlegen(String administratorId, String abstimmungId, Abstimmungszeitraum z) {
        transaktion.ausfuehren(() -> {
            Abstimmung a = ladeUndPruefeEigentuemer(administratorId, abstimmungId);
            a.zeitraumFestlegen(z);
            abstimmungen.speichere(a);
            return null;
        });
    }
    public void optionHinzufuegen(String administratorId, String abstimmungId, Abstimmungsoption o) {
        transaktion.ausfuehren(() -> {
            Abstimmung a = ladeUndPruefeEigentuemer(administratorId, abstimmungId);
            a.optionHinzufuegen(o);
            abstimmungen.speichere(a);
            return null;
        });
    }
    public void starteAbstimmung(String administratorId, String abstimmungId) {
        Instant jetzt = transaktion.ausfuehren(() -> {
            Abstimmung a = ladeUndPruefeEigentuemer(administratorId, abstimmungId);
            Instant zeitpunkt = clock.instant();
            a.starten(zeitpunkt);
            abstimmungen.speichere(a);
            return zeitpunkt;
        });
        events.publiziere(new AbstimmungGestartet(abstimmungId, jetzt));
    }
    public void schliesseAbstimmung(String administratorId, String abstimmungId) {
        Instant jetzt = transaktion.ausfuehren(() -> {
            Abstimmung a = ladeUndPruefeEigentuemer(administratorId, abstimmungId);
            a.schliessen();
            abstimmungen.speichere(a);
            return clock.instant();
        });
        events.publiziere(new AbstimmungGeschlossen(abstimmungId, jetzt));
    }
    private Abstimmung ladeUndPruefeEigentuemer(String adminId, String id) {
        pruefeAdministrator(adminId);
        Abstimmung a = abstimmungen.findeNachId(id)
            .orElseThrow(() -> new DomaenenAusnahme("Abstimmung nicht gefunden"));
        if (!a.administratorId().equals(adminId)) {
            throw new DomaenenAusnahme("Keine Verwaltungsberechtigung für diese Abstimmung");
        }
        return a;
    }
    private void pruefeAdministrator(String adminId) {
        Nutzer konto = nutzer.findeNachId(adminId)
            .orElseThrow(() -> new DomaenenAusnahme("Administrator nicht gefunden"));
        if (!(konto instanceof Administrator) || !konto.istEmailVerifiziert()) {
            throw new DomaenenAusnahme("Administratorberechtigung fehlt");
        }
    }
}
