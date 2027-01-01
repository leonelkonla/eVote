
package de.evote.application.eventhandler;

import de.evote.domain.gemeinsam.DomainEvent;

@FunctionalInterface
public interface DomainEventHandler<T extends DomainEvent> {

    void verarbeite(T ereignis);
}
