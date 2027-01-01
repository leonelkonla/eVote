
package de.evote.infrastructure;

import de.evote.domain.ergebnisauswertung.Bekanntmachung;
import de.evote.domain.ergebnisauswertung.BekanntmachungRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryBekanntmachungRepository
        implements BekanntmachungRepository {

    private final Map<String, Bekanntmachung> daten =
            new HashMap<>();

    @Override
    public synchronized Optional<Bekanntmachung>
            findeNachAbstimmungId(String abstimmungId) {

        return Optional.ofNullable(
                daten.get(abstimmungId)
        );
    }

    @Override
    public synchronized Bekanntmachung
            speichereFallsNichtVorhanden(
                    Bekanntmachung bekanntmachung) {

        Objects.requireNonNull(bekanntmachung);

        return daten.computeIfAbsent(
                bekanntmachung.abstimmungId(),
                id -> bekanntmachung
        );
    }

    @Override
    public synchronized List<Bekanntmachung> findeAlle() {

        return List.copyOf(daten.values());
    }
}
