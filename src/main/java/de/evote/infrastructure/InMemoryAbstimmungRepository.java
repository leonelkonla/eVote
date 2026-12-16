package de.evote.infrastructure;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import de.evote.domain.Abstimmung;
import de.evote.domain.AbstimmungRepository;

public class InMemoryAbstimmungRepository implements AbstimmungRepository {

    // LinkedHashMap behält die Einfügereihenfolge, gleiche ID überschreibt
    private final Map<String, Abstimmung> abstimmungen = new LinkedHashMap<>();

    @Override
    public void speichern(Abstimmung abstimmung) {
        abstimmungen.put(abstimmung.getId(), abstimmung);
    }

    @Override
    public Optional<Abstimmung> findeNachId(String id) {
        return Optional.ofNullable(abstimmungen.get(id));
    }

    @Override
    public List<Abstimmung> findeAlle() {
        return List.copyOf(abstimmungen.values());
    }
}
