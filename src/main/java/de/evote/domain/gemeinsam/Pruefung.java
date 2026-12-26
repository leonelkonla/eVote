package de.evote.domain.gemeinsam;

public final class Pruefung {
    private Pruefung() { }
    public static String text(String value, String feld) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(feld + " darf nicht leer sein");
        }
        return value.trim();
    }
}
