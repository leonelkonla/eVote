package de.evote.infrastructure;

import de.evote.domain.gemeinsam.DomainEvent;
import de.evote.domain.gemeinsam.EventPublisher;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Simple event log; no durable delivery, subscriptions or transactional outbox. */
public final class InMemoryEventPublisher implements EventPublisher {
    private final CopyOnWriteArrayList<DomainEvent> ereignisse = new CopyOnWriteArrayList<>();
    @Override public void publiziere(DomainEvent ereignis) { ereignisse.add(ereignis); }
    public List<DomainEvent> ereignisse() { return List.copyOf(ereignisse); }
}
