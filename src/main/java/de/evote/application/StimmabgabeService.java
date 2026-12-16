package de.evote.application;

import java.time.Instant;
import java.util.UUID;

import de.evote.domain.Abstimmung;
import de.evote.domain.AbstimmungRepository;
import de.evote.domain.StimmabgabeRepository;
import de.evote.domain.StimmeAbgegeben;
import de.evote.domain.Stimmzettel;
import de.evote.domain.Teilnahme;

// Entscheidungsraute aus dem Event Storming: offen, gültige Option, noch keine Teilnahme?
public class StimmabgabeService {

    private final AbstimmungRepository abstimmungRepository;
    private final StimmabgabeRepository stimmabgabeRepository;

    public StimmabgabeService(AbstimmungRepository abstimmungRepository,
            StimmabgabeRepository stimmabgabeRepository) {
        this.abstimmungRepository = abstimmungRepository;
        this.stimmabgabeRepository = stimmabgabeRepository;
    }

    public StimmeAbgegeben stimmeAbgeben(String buergerId, String abstimmungId, String optionId,
            Instant zeitpunkt) {
        Abstimmung abstimmung = abstimmungRepository.findeNachId(abstimmungId)
                .orElseThrow(() -> new AbstimmungNichtGefundenException(abstimmungId));

        if (!abstimmung.pruefeStimmabgabe(optionId, zeitpunkt)) {
            throw new StimmabgabeAbgelehntException("Abstimmung nicht offen oder Option ungültig");
        }
        if (stimmabgabeRepository.hatTeilgenommen(buergerId, abstimmungId)) {
            throw new StimmabgabeAbgelehntException("Bürger hat bereits teilgenommen");
        }

        stimmabgabeRepository.speichern(
                new Teilnahme(buergerId, abstimmungId, zeitpunkt),
                new Stimmzettel(UUID.randomUUID().toString(), abstimmungId, optionId, zeitpunkt));
        return new StimmeAbgegeben(abstimmungId, optionId, zeitpunkt);
    }
}
