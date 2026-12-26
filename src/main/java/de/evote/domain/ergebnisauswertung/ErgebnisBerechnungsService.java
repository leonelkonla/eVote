package de.evote.domain.ergebnisauswertung;

import de.evote.domain.abstimmungsverwaltung.Abstimmung;
import de.evote.domain.stimmabgabe.Stimmzettel;
import de.evote.domain.gemeinsam.DomaenenAusnahme;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class ErgebnisBerechnungsService {
    public Abstimmungsergebnis berechne(Abstimmung abstimmung, List<Stimmzettel> stimmzettel) {
        var optionen = abstimmung.optionen().stream()
            .map(o -> o.id()).collect(Collectors.toSet());
        if (stimmzettel.stream().anyMatch(s -> !s.abstimmungId().equals(abstimmung.id()) ||
                                               !optionen.contains(s.optionId()))) {
            throw new DomaenenAusnahme("Ungültige Stimmzetteldaten in der Auswertung");
        }
        Map<String, Long> stimmen = new LinkedHashMap<>();
        abstimmung.optionen().forEach(o -> stimmen.put(o.id(), 0L));
        stimmzettel.stream().collect(Collectors.groupingBy(
            Stimmzettel::optionId, Collectors.counting()
        )).forEach(stimmen::put);
        return new Abstimmungsergebnis(abstimmung.id(), stimmen, false);
    }
}
