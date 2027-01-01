
package de.evote.application.eventhandler;

import de.evote.application.BekanntmachungService;
import de.evote.domain.ereignisse.ErgebnisVeroeffentlicht;

import java.util.Objects;

public final class ErgebnisVeroeffentlichtHandler
        implements DomainEventHandler<ErgebnisVeroeffentlicht> {

    private final BekanntmachungService service;

    public ErgebnisVeroeffentlichtHandler(
            BekanntmachungService service) {

        this.service =
                Objects.requireNonNull(service);
    }

    @Override
    public void verarbeite(
            ErgebnisVeroeffentlicht ereignis) {

        service.verarbeiteErgebnisVeroeffentlicht(
                ereignis
        );
    }
}
