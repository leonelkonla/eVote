package de.evote.application;

import de.evote.domain.abstimmungsverwaltung.Abstimmung;
import de.evote.domain.abstimmungsverwaltung.AbstimmungRepository;
import de.evote.domain.abstimmungsverwaltung.Abstimmungsstatus;
import de.evote.domain.gemeinsam.TransaktionsGrenze;
import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Read-only projection for the UI, never exposes mutable aggregate references. */
public final class AbstimmungsUebersichtService {
    public record Option(String id, String text) { }
    public record Eintrag(String id, String titel, String beschreibung, String status,
                          boolean abstimmbar, List<Option> optionen) { }

    private final AbstimmungRepository repository;
    private final TransaktionsGrenze transaktion;
    private final Clock clock;

    public AbstimmungsUebersichtService(AbstimmungRepository repository,
                                       TransaktionsGrenze transaktion, Clock clock) {
        this.repository = Objects.requireNonNull(repository);
        this.transaktion = Objects.requireNonNull(transaktion);
        this.clock = Objects.requireNonNull(clock);
    }

    public List<Eintrag> alle() {
        return transaktion.ausfuehren(() -> repository.findeAlle().stream()
            .sorted(Comparator.comparing(Abstimmung::titel))
            .map(a -> new Eintrag(
                a.id(), a.titel(), a.beschreibung(), a.status().name(),
                a.istAktiv(clock.instant()),
                a.optionen().stream().map(o -> new Option(o.id(), o.text())).toList()
            )).toList());
    }
}
