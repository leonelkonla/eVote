package de.evote.domain.abstimmungsverwaltung;

import de.evote.domain.gemeinsam.DomaenenAusnahme;
import de.evote.domain.gemeinsam.Pruefung;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Aggregate root: the only place to change status, period and options. */
public final class Abstimmung {
    private final String id;
    private final String administratorId;
    private final String titel;
    private final String beschreibung;
    private Abstimmungsstatus status = Abstimmungsstatus.ENTWURF;
    private Abstimmungszeitraum zeitraum;
    private final List<Abstimmungsoption> optionen = new ArrayList<>();

    public Abstimmung(String id, String administratorId, String titel, String beschreibung) {
        this.id = Pruefung.text(id, "Abstimmungs-ID");
        this.administratorId = Pruefung.text(administratorId, "Administrator-ID");
        this.titel = Pruefung.text(titel, "Titel");
        this.beschreibung = Pruefung.text(beschreibung, "Beschreibung");
        if (this.titel.length() > 150) { throw new IllegalArgumentException("Titel zu lang"); }
    }
    public String id() { return id; }
    public String administratorId() { return administratorId; }
    public String titel() { return titel; }
    public String beschreibung() { return beschreibung; }
    public Abstimmungsstatus status() { return status; }
    public Abstimmungszeitraum zeitraum() { return zeitraum; }
    public List<Abstimmungsoption> optionen() { return List.copyOf(optionen); }

    public void zeitraumFestlegen(Abstimmungszeitraum wert) {
        nurEntwurf();
        this.zeitraum = Objects.requireNonNull(wert);
    }
    public void optionHinzufuegen(Abstimmungsoption option) {
        nurEntwurf();
        Objects.requireNonNull(option);
        if (optionen.stream().anyMatch(o -> o.id().equals(option.id()) ||
                o.text().equalsIgnoreCase(option.text()))) {
            throw new DomaenenAusnahme("Option bereits vorhanden");
        }
        optionen.add(option);
    }
    public void starten(Instant jetzt) {
        Objects.requireNonNull(jetzt);
        nurEntwurf();
        if (zeitraum == null || optionen.size() < 2) {
            throw new DomaenenAusnahme("Es werden ein Zeitraum und mindestens zwei Optionen benötigt");
        }
        if (!jetzt.isBefore(zeitraum.ende())) {
            throw new DomaenenAusnahme("Abstimmungszeitraum ist bereits abgelaufen");
        }
        status = Abstimmungsstatus.AKTIV;
    }
    public void schliessen() {
        if (status != Abstimmungsstatus.AKTIV) {
            throw new DomaenenAusnahme("Nur aktive Abstimmungen dürfen geschlossen werden");
        }
        status = Abstimmungsstatus.GESCHLOSSEN;
    }
    public boolean istAktiv(Instant jetzt) {
        return status == Abstimmungsstatus.AKTIV && zeitraum != null && zeitraum.enthaelt(jetzt);
    }
    public void pruefeStimmabgabe(String optionId, Instant jetzt) {
        if (!istAktiv(jetzt)) {
            throw new DomaenenAusnahme("Abstimmung ist nicht im aktiven Abstimmungszeitraum");
        }
        if (optionId == null || optionen.stream().noneMatch(o -> o.id().equals(optionId))) {
            throw new DomaenenAusnahme("Option gehört nicht zu dieser Abstimmung");
        }
    }
    private void nurEntwurf() {
        if (status != Abstimmungsstatus.ENTWURF) {
            throw new DomaenenAusnahme("Änderungen sind nur im Entwurf erlaubt");
        }
    }
}
