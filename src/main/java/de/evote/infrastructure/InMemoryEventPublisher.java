
package de.evote.infrastructure;

import de.evote.application.eventhandler.DomainEventHandler;
import de.evote.domain.gemeinsam.DomainEvent;
import de.evote.domain.gemeinsam.EventPublisher;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryEventPublisher
        implements EventPublisher {

    private final List<DomainEvent> ereignisse =
            new CopyOnWriteArrayList<>();

    private final Map<Class<? extends DomainEvent>,
            List<DomainEventHandler<DomainEvent>>> handler =
            new ConcurrentHashMap<>();

    public <T extends DomainEvent> void registriere(
            Class<T> ereignistyp,
            DomainEventHandler<T> eventHandler) {

        Objects.requireNonNull(ereignistyp);
        Objects.requireNonNull(eventHandler);

        handler.computeIfAbsent(
                ereignistyp,
                typ -> new CopyOnWriteArrayList<>()
        ).add(event ->
                eventHandler.verarbeite(
                        ereignistyp.cast(event)
                )
        );
    }

    @Override
    public void publiziere(DomainEvent ereignis) {

        Objects.requireNonNull(ereignis);

        ereignisse.add(ereignis);

        List<DomainEventHandler<DomainEvent>> passendeHandler =
                handler.getOrDefault(
                        ereignis.getClass(),
                        List.of()
                );

        for (DomainEventHandler<DomainEvent> eventHandler
                : passendeHandler) {

            eventHandler.verarbeite(ereignis);
        }
    }

    public List<DomainEvent> ereignisse() {
        return List.copyOf(ereignisse);
    }
}
