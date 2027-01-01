
package de.evote;

import de.evote.domain.ereignisse.AbstimmungGeschlossen;
import de.evote.domain.ereignisse.AbstimmungGestartet;
import de.evote.infrastructure.InMemoryEventPublisher;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryEventPublisherTest {

    private InMemoryEventPublisher publisher;

    private static final Instant JETZT =
            Instant.parse("2026-11-02T12:00:00Z");

    @BeforeEach
    void setUp() {
        publisher = new InMemoryEventPublisher();
    }

    @Test
    void publiziertesEreignisWirdGespeichert() {

        var event =
                new AbstimmungGeschlossen("a1", JETZT);

        publisher.publiziere(event);

        assertEquals(1, publisher.ereignisse().size());
        assertEquals(event, publisher.ereignisse().get(0));
    }

    @Test
    void registrierterHandlerEmpfaengtEreignis() {

        List<AbstimmungGeschlossen> empfangen =
                new ArrayList<>();

        publisher.registriere(
                AbstimmungGeschlossen.class,
                empfangen::add
        );

        var event =
                new AbstimmungGeschlossen("a1", JETZT);

        publisher.publiziere(event);

        assertEquals(List.of(event), empfangen);
    }

    @Test
    void handlerEmpfaengtNurPassendenEreignistyp() {

        AtomicInteger aufrufe = new AtomicInteger();

        publisher.registriere(
                AbstimmungGeschlossen.class,
                event -> aufrufe.incrementAndGet()
        );

        publisher.publiziere(
                new AbstimmungGestartet("a1", JETZT)
        );

        assertEquals(0, aufrufe.get());
    }

    @Test
    void mehrereHandlerEmpfangenDasselbeEreignis() {

        AtomicInteger aufrufe = new AtomicInteger();

        publisher.registriere(
                AbstimmungGeschlossen.class,
                event -> aufrufe.incrementAndGet()
        );

        publisher.registriere(
                AbstimmungGeschlossen.class,
                event -> aufrufe.incrementAndGet()
        );

        publisher.publiziere(
                new AbstimmungGeschlossen("a1", JETZT)
        );

        assertEquals(2, aufrufe.get());
    }

    @Test
    void ereignisOhneHandlerWirdWeiterhinGespeichert() {

        publisher.publiziere(
                new AbstimmungGestartet("a1", JETZT)
        );

        assertEquals(1, publisher.ereignisse().size());
    }

    @Test
    void nullEreignisWirdAbgelehnt() {

        assertThrows(
                NullPointerException.class,
                () -> publisher.publiziere(null)
        );
    }

    @Test
    void handlerFehlerWirdNichtVerschluckt() {

        publisher.registriere(
                AbstimmungGeschlossen.class,
                event -> {
                    throw new IllegalStateException(
                            "Verarbeitung fehlgeschlagen"
                    );
                }
        );

        assertThrows(
                IllegalStateException.class,
                () -> publisher.publiziere(
                        new AbstimmungGeschlossen("a1", JETZT)
                )
        );

        assertEquals(1, publisher.ereignisse().size());
    }
}
