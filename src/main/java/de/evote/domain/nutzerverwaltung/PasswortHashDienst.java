package de.evote.domain.nutzerverwaltung;

public interface PasswortHashDienst {
    String hash(String passwort);
    boolean stimmtUeberein(String passwort, String gespeicherterHash);
}
