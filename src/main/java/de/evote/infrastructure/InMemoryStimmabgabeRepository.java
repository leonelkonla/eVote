package de.evote.infrastructure;

import java.util.ArrayList;
import java.util.List;

import de.evote.domain.StimmabgabeRepository;
import de.evote.domain.Stimmzettel;
import de.evote.domain.Teilnahme;

public class InMemoryStimmabgabeRepository implements StimmabgabeRepository {

    private final List<Teilnahme> teilnahmen = new ArrayList<>();
    private final List<Stimmzettel> stimmzettel = new ArrayList<>();

    @Override
    public boolean hatTeilgenommen(String buergerId, String abstimmungId) {
        return teilnahmen.stream().anyMatch(t -> t.getBuergerId().equals(buergerId)
                && t.getAbstimmungId().equals(abstimmungId));
    }

    // Prüfung und Speichern in einem Schritt, wie ein Unique-Constraint in einer Datenbank
    @Override
    public void speichern(Teilnahme teilnahme, Stimmzettel zettel) {
        if (hatTeilgenommen(teilnahme.getBuergerId(), teilnahme.getAbstimmungId())) {
            throw new IllegalStateException("Bürger hat bereits an dieser Abstimmung teilgenommen");
        }
        teilnahmen.add(teilnahme);
        stimmzettel.add(zettel);
    }

    @Override
    public List<Stimmzettel> findeStimmzettel(String abstimmungId) {
        return stimmzettel.stream()
                .filter(z -> z.getAbstimmungId().equals(abstimmungId))
                .toList();
    }
}
