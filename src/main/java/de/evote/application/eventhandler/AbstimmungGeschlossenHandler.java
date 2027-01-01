
package de.evote.application.eventhandler;

import de.evote.application.ErgebnisService;
import de.evote.domain.ereignisse.AbstimmungGeschlossen;

import java.util.Objects;

public final class AbstimmungGeschlossenHandler
        implements DomainEventHandler<AbstimmungGeschlossen> {

    private final ErgebnisService ergebnisService;

    public AbstimmungGeschlossenHandler(
            ErgebnisService ergebnisService) {

        this.ergebnisService =
                Objects.requireNonNull(ergebnisService);
    }

    @Override
    public void verarbeite(
            AbstimmungGeschlossen ereignis) {

        ergebnisService.verarbeiteAbstimmungGeschlossen(
                ereignis
        );
    }
}
