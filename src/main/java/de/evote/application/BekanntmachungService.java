
package de.evote.application;

import de.evote.domain.ereignisse.ErgebnisVeroeffentlicht;
import de.evote.domain.ergebnisauswertung.Bekanntmachung;
import de.evote.domain.ergebnisauswertung.BekanntmachungRepository;
import de.evote.domain.gemeinsam.TransaktionsGrenze;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class BekanntmachungService {

    private final ErgebnisService ergebnisService;

    private final BekanntmachungRepository repository;

    private final TransaktionsGrenze transaktion;

    public BekanntmachungService(
            ErgebnisService ergebnisService,
            BekanntmachungRepository repository,
            TransaktionsGrenze transaktion) {

        this.ergebnisService =
                Objects.requireNonNull(ergebnisService);

        this.repository =
                Objects.requireNonNull(repository);

        this.transaktion =
                Objects.requireNonNull(transaktion);
    }

    public Bekanntmachung verarbeiteErgebnisVeroeffentlicht(
            ErgebnisVeroeffentlicht ereignis) {

        Objects.requireNonNull(ereignis);

        return transaktion.ausfuehren(() -> {

            // Prüft, ob das Ergebnis tatsächlich
            // vorhanden und veröffentlicht ist.
            ergebnisService.ladeErgebnis(
                    ereignis.abstimmungId()
            );

            Bekanntmachung bekanntmachung =
                    new Bekanntmachung(
                            ereignis.abstimmungId(),
                            ereignis.eingetretenAm()
                    );

            return repository
                    .speichereFallsNichtVorhanden(
                            bekanntmachung
                    );
        });
    }

    public List<Bekanntmachung> ladeBekanntmachungen() {

        return repository.findeAlle()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Bekanntmachung::veroeffentlichtAm
                        ).reversed()
                        .thenComparing(
                                Bekanntmachung::abstimmungId
                        )
                )
                .toList();
    }
}
