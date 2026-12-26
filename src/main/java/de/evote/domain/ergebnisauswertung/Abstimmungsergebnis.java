package de.evote.domain.ergebnisauswertung;

import de.evote.domain.gemeinsam.Pruefung;
import java.util.Map;
import java.util.Objects;

/** Immutable read model. Total count is always derived, never independently writable. */
public record Abstimmungsergebnis(String abstimmungId,
                                  Map<String, Long> stimmenJeOption,
                                  boolean veroeffentlicht) {
    public Abstimmungsergebnis {
        abstimmungId = Pruefung.text(abstimmungId, "Abstimmungs-ID");
        stimmenJeOption = Map.copyOf(Objects.requireNonNull(stimmenJeOption));
        if (stimmenJeOption.values().stream().anyMatch(v -> v == null || v < 0)) {
            throw new IllegalArgumentException("Negative oder null Stimmen nicht erlaubt");
        }
    }
    public long gesamtstimmen() {
        return stimmenJeOption.values().stream().mapToLong(Long::longValue).sum();
    }
    public long stimmenFuer(String optionId) {
        return stimmenJeOption.getOrDefault(optionId, 0L);
    }
    public Abstimmungsergebnis freigeben() {
        if (veroeffentlicht) {
            throw new de.evote.domain.gemeinsam.DomaenenAusnahme("Ergebnis ist bereits veröffentlicht");
        }
        return new Abstimmungsergebnis(abstimmungId, stimmenJeOption, true);
    }
}
