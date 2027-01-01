
package de.evote.application;

import de.evote.domain.abstimmungsverwaltung.*;
import de.evote.domain.ereignisse.AbstimmungGeschlossen;
import de.evote.domain.ereignisse.ErgebnisVeroeffentlicht;
import de.evote.domain.ergebnisauswertung.*;
import de.evote.domain.gemeinsam.*;
import de.evote.domain.nutzerverwaltung.*;
import de.evote.domain.stimmabgabe.*;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

public final class ErgebnisService {

    private final NutzerRepository nutzer;
    private final AbstimmungRepository abstimmungen;
    private final StimmabgabeRepository stimmen;
    private final ErgebnisRepository ergebnisse;
    private final ErgebnisBerechnungsService berechnung;
    private final TransaktionsGrenze transaktion;
    private final EventPublisher events;
    private final Clock clock;

    public ErgebnisService(
            NutzerRepository nutzer,
            AbstimmungRepository abstimmungen,
            StimmabgabeRepository stimmen,
            ErgebnisRepository ergebnisse,
            ErgebnisBerechnungsService berechnung,
            TransaktionsGrenze transaktion,
            EventPublisher events,
            Clock clock) {

        this.nutzer = Objects.requireNonNull(nutzer);
        this.abstimmungen = Objects.requireNonNull(abstimmungen);
        this.stimmen = Objects.requireNonNull(stimmen);
        this.ergebnisse = Objects.requireNonNull(ergebnisse);
        this.berechnung = Objects.requireNonNull(berechnung);
        this.transaktion = Objects.requireNonNull(transaktion);
        this.events = Objects.requireNonNull(events);
        this.clock = Objects.requireNonNull(clock);
    }

    /**
     * Explizite Ergebnisberechnung durch einen Administrator.
     * Bisheriges Implementiertes bleibt erhalten.
     */
    public Abstimmungsergebnis berechneErgebnis(
            String adminId, String abstimmungId) {

        return transaktion.ausfuehren(() -> {

            Abstimmung abstimmung =
                    pruefeEigentuemerUndAbschluss(
                            adminId, abstimmungId
                    );

            if (ergebnisse.findeNachAbstimmungId(
                    abstimmungId).isPresent()) {

                throw new DomaenenAusnahme(
                        "Ergebnis bereits berechnet"
                );
            }

            return berechneUndSpeichere(abstimmung);
        });
    }

    /**
     * Interne, idempotente Verarbeitung des Domain Events.
     * Nicht als öffentlicher Benutzer-Use-Case gedacht.
     */
    public Abstimmungsergebnis verarbeiteAbstimmungGeschlossen(
            AbstimmungGeschlossen ereignis) {

        Objects.requireNonNull(ereignis);

        return transaktion.ausfuehren(() -> {

            Abstimmung abstimmung =
                    ladeGeschlosseneAbstimmung(
                            ereignis.abstimmungId()
                    );

            return ergebnisse.findeNachAbstimmungId(
                    abstimmung.id()
            ).orElseGet(() ->
                    berechneUndSpeichere(abstimmung)
            );
        });
    }

    /**
     * Gemeinsame Berechnungslogik.
     */
    private Abstimmungsergebnis berechneUndSpeichere(
            Abstimmung abstimmung) {

        Abstimmungsergebnis ergebnis =
                berechnung.berechne(
                        abstimmung,
                        stimmen.ladeStimmzettel(
                                abstimmung.id()
                        )
                );

        ergebnisse.speichere(ergebnis);

        return ergebnis;
    }

    public void veroeffentlicheErgebnis(
            String adminId, String abstimmungId) {

        Instant jetzt = transaktion.ausfuehren(() -> {

            pruefeEigentuemerUndAbschluss(
                    adminId, abstimmungId
            );

            Abstimmungsergebnis ergebnis =
                    ergebnisse.findeNachAbstimmungId(
                            abstimmungId
                    ).orElseThrow(() ->
                            new DomaenenAusnahme(
                                    "Ergebnis noch nicht berechnet"
                            )
                    );

            ergebnisse.speichere(ergebnis.freigeben());

            return clock.instant();
        });

        events.publiziere(
                new ErgebnisVeroeffentlicht(
                        abstimmungId, jetzt
                )
        );
    }

    public Abstimmungsergebnis ladeErgebnis(
            String abstimmungId) {

        Abstimmungsergebnis ergebnis =
                ergebnisse.findeNachAbstimmungId(
                        abstimmungId
                ).orElseThrow(() ->
                        new DomaenenAusnahme(
                                "Ergebnis nicht verfügbar"
                        )
                );

        if (!ergebnis.veroeffentlicht()) {
            throw new DomaenenAusnahme(
                    "Ergebnis noch nicht veröffentlicht"
            );
        }

        return ergebnis;
    }

    private Abstimmung ladeGeschlosseneAbstimmung(
            String abstimmungId) {

        Abstimmung abstimmung =
                abstimmungen.findeNachId(abstimmungId)
                        .orElseThrow(() ->
                                new DomaenenAusnahme(
                                        "Abstimmung nicht gefunden"
                                )
                        );

        if (abstimmung.status()
                != Abstimmungsstatus.GESCHLOSSEN) {

            throw new DomaenenAusnahme(
                    "Ergebnis erst nach Abschluss erlaubt"
            );
        }

        return abstimmung;
    }

    private Abstimmung pruefeEigentuemerUndAbschluss(
            String adminId, String abstimmungId) {

        Nutzer konto =
                nutzer.findeNachId(adminId)
                        .orElseThrow(() ->
                                new DomaenenAusnahme(
                                        "Administrator nicht gefunden"
                                )
                        );

        if (!(konto instanceof Administrator)
                || !konto.istEmailVerifiziert()) {

            throw new DomaenenAusnahme(
                    "Administratorberechtigung fehlt"
            );
        }

        Abstimmung abstimmung =
                ladeGeschlosseneAbstimmung(abstimmungId);

        if (!abstimmung.administratorId().equals(adminId)) {

            throw new DomaenenAusnahme(
                    "Administrator ist nicht Eigentümer"
            );
        }

        return abstimmung;
    }
}
