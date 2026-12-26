package de.evote.domain.nutzerverwaltung;

import java.util.regex.Pattern;

/** Practical subset of email syntax, not an RFC-complete parser and not ownership verification. */
public record EmailAdresse(String wert) {
    private static final Pattern MUSTER = Pattern.compile(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+$"
    );
    public EmailAdresse {
        if (wert == null || wert.length() > 254 || !MUSTER.matcher(wert).matches()) {
            throw new IllegalArgumentException("Ungültiges E-Mail-Format");
        }
        String[] parts = wert.split("@", -1);
        if (parts[0].length() > 64 || parts[0].startsWith(".") ||
            parts[0].endsWith(".") || parts[0].contains("..")) {
            throw new IllegalArgumentException("Ungültiger lokaler Teil");
        }
        for (String label : parts[1].split("\\.", -1)) {
            if (label.isBlank() || label.length() > 63 || label.startsWith("-") || label.endsWith("-")) {
                throw new IllegalArgumentException("Ungültige E-Mail-Domain");
            }
        }
        wert = wert.toLowerCase(java.util.Locale.ROOT);
    }
}
