package de.evote.domain.nutzerverwaltung;

import java.util.Optional;

public interface NutzerRepository {
    Optional<Nutzer> findeNachId(String id);
    Optional<Nutzer> findeNachEmail(EmailAdresse email);
    void speichere(Nutzer nutzer);
}
