package de.evote.infrastructure;

import de.evote.domain.abstimmungsverwaltung.*;
import java.util.*;

/** Stores aggregate references. All mutations must use the shared Tx boundary. */
public final class InMemoryAbstimmungRepository implements AbstimmungRepository {
    private final Map<String, Abstimmung> abstimmungen = new HashMap<>();
    @Override public synchronized Optional<Abstimmung> findeNachId(String id) {
        return Optional.ofNullable(abstimmungen.get(id));
    }
    @Override public synchronized List<Abstimmung> findeAktive() {
        return abstimmungen.values().stream()
            .filter(a -> a.status() == Abstimmungsstatus.AKTIV).toList();
    }
    @Override public synchronized List<Abstimmung> findeAlle() {
        return List.copyOf(abstimmungen.values());
    }
    @Override public synchronized void speichere(Abstimmung a) { abstimmungen.put(a.id(), a); }
}
