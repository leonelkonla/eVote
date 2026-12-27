package de.evote.domain.abstimmungsverwaltung;

import java.util.List;
import java.util.Optional;

public interface AbstimmungRepository {
    Optional<Abstimmung> findeNachId(String id);
    List<Abstimmung> findeAktive();
    List<Abstimmung> findeAlle();
    void speichere(Abstimmung abstimmung);
}
