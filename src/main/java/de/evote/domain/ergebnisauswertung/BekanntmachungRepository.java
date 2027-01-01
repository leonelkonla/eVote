
package de.evote.domain.ergebnisauswertung;

import java.util.List;
import java.util.Optional;

public interface BekanntmachungRepository {

    Optional<Bekanntmachung> findeNachAbstimmungId(
            String abstimmungId
    );

    Bekanntmachung speichereFallsNichtVorhanden(
            Bekanntmachung bekanntmachung
    );

    List<Bekanntmachung> findeAlle();
}
