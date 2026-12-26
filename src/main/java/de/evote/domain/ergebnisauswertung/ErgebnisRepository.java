package de.evote.domain.ergebnisauswertung;

import java.util.Optional;

public interface ErgebnisRepository {
    Optional<Abstimmungsergebnis> findeNachAbstimmungId(String abstimmungId);
    void speichere(Abstimmungsergebnis ergebnis);
}

