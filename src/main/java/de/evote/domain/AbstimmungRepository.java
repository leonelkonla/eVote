package de.evote.domain;

import java.util.List;
import java.util.Optional;

// Port: die Domain legt fest, was sie braucht; wie gespeichert wird, entscheidet der Adapter
public interface AbstimmungRepository {

    void speichern(Abstimmung abstimmung);

    Optional<Abstimmung> findeNachId(String id);

    List<Abstimmung> findeAlle();
}
