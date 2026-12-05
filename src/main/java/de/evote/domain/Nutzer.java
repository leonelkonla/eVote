package de.evote.domain;

public abstract class Nutzer {
	
    private final String id;
    private final String email;
    private final String passwortHash;
    private final boolean emailVerifiziert;

    protected Nutzer(String id, String email, String passwortHash, boolean emailVerifiziert) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Nutzer-ID fehlt");
        this.id = id;
        this.email = email;
        this.passwortHash = passwortHash;
        this.emailVerifiziert = emailVerifiziert;
    }

    public String getId() {
    	
    	return id; 
    }
    public boolean istVerifiziert() {
    	return emailVerifiziert;
    }

	public String getPasswortHash() {
		return passwortHash;
	}

	
	public String getEmail() {
		return email;
	}

}
