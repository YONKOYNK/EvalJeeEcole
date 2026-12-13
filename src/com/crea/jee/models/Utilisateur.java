package com.crea.jee.models;

import java.io.Serializable;

/**
 * Compte de connexion à l'application (table "utilisateur").
 * <p>
 * Un objet de cette classe est rangé dans la session HTTP une fois l'utilisateur connecté :
 * il doit donc être {@link Serializable}, et l'empreinte du mot de passe n'y est jamais conservée.
 */
public class Utilisateur implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Les deux niveaux de droits de l'application. */
    public enum Role { ADMIN, UTILISATEUR }

    /** Identifiant de connexion (clé primaire) */
    private String login;
    /** Empreinte PBKDF2 du mot de passe (null pour l'objet rangé en session) */
    private String motDePasse;
    /** Rôle de l'utilisateur */
    private Role role;

    /** Constructeur vide */
    public Utilisateur() {}

    /** Constructeur complet */
    public Utilisateur(String login, String motDePasse, Role role) {
        this.login = login; this.motDePasse = motDePasse; this.role = role;
    }

    // --- Getters / Setters ---
    public String getLogin() { return login; } public void setLogin(String login) { this.login = login; }
    public String getMotDePasse() { return motDePasse; } public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public Role getRole() { return role; } public void setRole(Role role) { this.role = role; }

    /** @return true si l'utilisateur a le rôle administrateur (utilisable en EL : {@code ${utilisateur.admin}}) */
    public boolean isAdmin() { return role == Role.ADMIN; }

    /** @return le rôle en clair, pour l'affichage */
    public String getLibelleRole() { return isAdmin() ? "Administrateur" : "Utilisateur"; }

    /** Représentation textuelle (sans le mot de passe) */
    @Override public String toString() { return "Utilisateur [login=" + login + ", role=" + role + "]"; }
}
