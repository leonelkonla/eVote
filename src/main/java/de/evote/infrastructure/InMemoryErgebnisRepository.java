package de.evote.infrastructure;

import de.evote.domain.ergebnisauswertung.*;
import java.util.*;

public final class InMemoryErgebnisRepository implements ErgebnisRepository {
    private final Map<String, Abstimmungsergebnis> daten = new HashMap<>();
    @Override public synchronized Optional<Abstimmungsergebnis> findeNachAbstimmungId(String id) {
        return Optional.ofNullable(daten.get(id));
    }
    @Override public synchronized void speichere(Abstimmungsergebnis ergebnis) {
        daten.put(ergebnis.abstimmungId(), ergebnis);
    }
}
