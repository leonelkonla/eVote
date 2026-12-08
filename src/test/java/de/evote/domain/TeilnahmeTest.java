package de.evote.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import de.evote.domain.Teilnahme;

class TeilnahmeTest {

    @Test
    void liefertBuergerIdUndAbstimmungId() {
        Teilnahme teilnahme = new Teilnahme("b1", "a1", Instant.parse("2026-12-15T12:00:00Z"));

        assertEquals("b1", teilnahme.getBuergerId());
        assertEquals("a1", teilnahme.getAbstimmungId());
    }
}
