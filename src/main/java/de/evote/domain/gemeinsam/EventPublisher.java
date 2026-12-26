package de.evote.domain.gemeinsam;

public interface EventPublisher {
    void publiziere(DomainEvent ereignis);
}
