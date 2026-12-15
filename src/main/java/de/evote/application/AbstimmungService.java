package de.evote.application;

import java.time.Instant;
import java.util.List;

import de.evote.domain.Abstimmung;
import de.evote.domain.AbstimmungGeschlossen;
import de.evote.domain.AbstimmungRepository;
import de.evote.domain.Abstimmungsoption;
import de.evote.domain.Abstimmungszeitraum;

// Koordiniert die Anwendungsfälle des Admins; die fachlichen Regeln prüft die Abstimmung selbst
public class AbstimmungService {

    private final AbstimmungRepository repository;

    public AbstimmungService(AbstimmungRepository repository) {
        this.repository = repository;
    }

    public Abstimmung erstelleAbstimmung(String id, String titel, String beschreibung,
            Abstimmungszeitraum zeitraum) {
        if (repository.findeNachId(id).isPresent()) {
            throw new IllegalArgumentException("Abstimmung mit ID " + id + " existiert bereits");
        }
        Abstimmung abstimmung = new Abstimmung(id, titel, beschreibung, zeitraum);
        repository.speichern(abstimmung);
        return abstimmung;
    }

    public void optionHinzufuegen(String abstimmungId, Abstimmungsoption option) {
        Abstimmung abstimmung = lade(abstimmungId);
        abstimmung.optionHinzufuegen(option);
        repository.speichern(abstimmung);
    }

    public void starteAbstimmung(String abstimmungId) {
        Abstimmung abstimmung = lade(abstimmungId);
        abstimmung.starten();
        repository.speichern(abstimmung);
    }

    public AbstimmungGeschlossen schliesseAbstimmung(String abstimmungId, Instant zeitpunkt) {
        Abstimmung abstimmung = lade(abstimmungId);
        AbstimmungGeschlossen event = abstimmung.schliessen(zeitpunkt);
        repository.speichern(abstimmung);
        return event;
    }

    public List<Abstimmung> aktiveAbstimmungen(Instant zeitpunkt) {
        return repository.findeAlle().stream()
                .filter(a -> a.istAktiv(zeitpunkt))
                .toList();
    }

    private Abstimmung lade(String abstimmungId) {
        return repository.findeNachId(abstimmungId)
                .orElseThrow(() -> new AbstimmungNichtGefundenException(abstimmungId));
    }
}
