package de.evote.infrastructure;

import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.domain.nutzerverwaltung.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

public final class InMemoryNutzerRepository implements NutzerRepository {
    private final Map<String, Nutzer> nutzer = new HashMap<>();
    @Override public synchronized Optional<Nutzer> findeNachId(String id) {
        return Optional.ofNullable(nutzer.get(id));
    }
    @Override public synchronized Optional<Nutzer> findeNachEmail(EmailAdresse email) {
        return nutzer.values().stream().filter(n -> n.email().equals(email)).findFirst();
    }
    @Override public synchronized void speichere(Nutzer wert) {
        boolean konflikt = nutzer.values().stream().anyMatch(n ->
            !n.id().equals(wert.id()) && n.email().equals(wert.email()));
        if (konflikt) { throw new DomaenenAusnahme("E-Mail schon registriert"); }
        nutzer.put(wert.id(), wert);
    }
}
