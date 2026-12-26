package de.evote.infrastructure;

import de.evote.domain.nutzerverwaltung.PasswortHashDienst;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Standard-library password hashing for a demo, not a security certification. */
public final class Pbkdf2PasswortHashDienst implements PasswortHashDienst {
    private static final int ITERATIONEN = 120_000;
    private static final int BITS = 256;
    private final SecureRandom zufall = new SecureRandom();

    @Override public String hash(String passwort) {
        if (passwort == null || passwort.length() < 10) {
            throw new IllegalArgumentException("Passwort muss mindestens 10 Zeichen enthalten");
        }
        byte[] salt = new byte[16];
        zufall.nextBytes(salt);
        return "pbkdf2-sha256$" + ITERATIONEN + "$" + Base64.getEncoder().encodeToString(salt)
             + "$" + Base64.getEncoder().encodeToString(ableiten(passwort, salt, ITERATIONEN));
    }
    @Override public boolean stimmtUeberein(String passwort, String gespeichert) {
        if (passwort == null || gespeichert == null) { return false; }
        try {
            String[] parts = gespeichert.split("\\$", -1);
            if (parts.length != 4 || !"pbkdf2-sha256".equals(parts[0])) { return false; }
            int iter = Integer.parseInt(parts[1]);
            if (iter < 100_000 || iter > 2_000_000) { return false; }
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] hash = Base64.getDecoder().decode(parts[3]);
            if (salt.length != 16 || hash.length != BITS / 8) { return false; }
            return MessageDigest.isEqual(hash, ableiten(passwort, salt, iter));
        } catch (IllegalArgumentException e) { return false; }
    }
    private byte[] ableiten(String passwort, byte[] salt, int iterationen) {
        PBEKeySpec spec = new PBEKeySpec(passwort.toCharArray(), salt, iterationen, BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Passwort-Hashing nicht verfügbar", e);
        } finally { spec.clearPassword(); }
    }
}
