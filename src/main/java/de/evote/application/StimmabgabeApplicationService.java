package de.evote.application;

import de.evote.domain.abstimmungsverwaltung.*;
import de.evote.domain.ereignisse.StimmeAbgegeben;
import de.evote.domain.gemeinsam.*;
import de.evote.domain.nutzerverwaltung.*;
import de.evote.domain.stimmabgabe.*;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Caller ID MUST come from a trusted server-side session, not a user-editable form field. */
public final class StimmabgabeApplicationService {
    private final NutzerRepository nutzer;
    private final AbstimmungRepository abstimmungen;
    private final StimmabgabeRepository stimmen;
    private final TransaktionsGrenze transaktion;
    private final EventPublisher events;
    private final Clock clock;

    public StimmabgabeApplicationService(NutzerRepository nutzer,
            AbstimmungRepository abstimmungen, StimmabgabeRepository stimmen,
            TransaktionsGrenze transaktion, EventPublisher events, Clock clock) {
        this.nutzer = Objects.requireNonNull(nutzer);
        this.abstimmungen = Objects.requireNonNull(abstimmungen);
        this.stimmen = Objects.requireNonNull(stimmen);
        this.transaktion = Objects.requireNonNull(transaktion);
        this.events = Objects.requireNonNull(events);
        this.clock = Objects.requireNonNull(clock);
    }
    public void stimmeAbgeben(String authentifizierteBuergerId, String abstimmungId, String optionId) {
        Instant jetzt = transaktion.ausfuehren(() -> {
            Nutzer konto = nutzer.findeNachId(authentifizierteBuergerId)
                .orElseThrow(() -> new DomaenenAusnahme("Bürger nicht gefunden"));
            if (!(konto instanceof Buerger) || !konto.istEmailVerifiziert()) {
                throw new DomaenenAusnahme("Bürger ist nicht stimmberechtigt");
            }
            Abstimmung abstimmung = abstimmungen.findeNachId(abstimmungId)
                .orElseThrow(() -> new DomaenenAusnahme("Abstimmung nicht gefunden"));
            Instant zeitpunkt = clock.instant();
            abstimmung.pruefeStimmabgabe(optionId, zeitpunkt);
            if (stimmen.hatTeilgenommen(authentifizierteBuergerId, abstimmungId)) {
                throw new DomaenenAusnahme("Bürger hat bereits abgestimmt");
            }
            Teilnahme teilnahme = new Teilnahme(authentifizierteBuergerId, abstimmungId, zeitpunkt);
            Stimmzettel stimmzettel = new Stimmzettel(UUID.randomUUID().toString(), abstimmungId, optionId);
            // Repository enforces uniqueness a second time, not just this pre-check.
            stimmen.speichereAtomar(teilnahme, stimmzettel);
            return zeitpunkt;
        });
        // Emitted ONLY after successful atomic store; delivery is best-effort in this demo.
        events.publiziere(new StimmeAbgegeben(abstimmungId, jetzt));
    }
}
