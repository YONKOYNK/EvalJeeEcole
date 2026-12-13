package com.crea.jee.models;

import java.util.Date;

/**
 * Un emprunt de livre dans l'historique (table "emprunt") : qui a emprunté quel livre, quand, et quand il l'a rendu.
 * Un emprunt en cours n'a pas de date de retour.
 */
public class Emprunt {
    /** Identifiant (auto-incrémenté) */
    private int id;
    /** Cote du livre emprunté */
    private String cote;
    /** Titre du livre (lu par jointure, pour l'affichage) */
    private String titre;
    /** Numéro de l'élève (null si l'élève a été supprimé depuis) */
    private String num;
    /** Nom de l'élève (lu par jointure, pour l'affichage) */
    private String nomEleve;
    /** Date et heure de l'emprunt */
    private Date dateEmprunt;
    /** Date et heure du retour (null si le livre n'est pas encore rendu) */
    private Date dateRetour;

    /** Constructeur vide */
    public Emprunt() {}

    /** Constructeur complet */
    public Emprunt(int id, String cote, String titre, String num, String nomEleve, Date dateEmprunt, Date dateRetour) {
        this.id = id; this.cote = cote; this.titre = titre; this.num = num; this.nomEleve = nomEleve;
        this.dateEmprunt = dateEmprunt; this.dateRetour = dateRetour;
    }

    // --- Getters / Setters ---
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public String getCote() { return cote; } public void setCote(String cote) { this.cote = cote; }
    public String getTitre() { return titre; } public void setTitre(String titre) { this.titre = titre; }
    public String getNum() { return num; } public void setNum(String num) { this.num = num; }
    public String getNomEleve() { return nomEleve; } public void setNomEleve(String nomEleve) { this.nomEleve = nomEleve; }
    public Date getDateEmprunt() { return dateEmprunt; } public void setDateEmprunt(Date dateEmprunt) { this.dateEmprunt = dateEmprunt; }
    public Date getDateRetour() { return dateRetour; } public void setDateRetour(Date dateRetour) { this.dateRetour = dateRetour; }

    /** @return true si le livre n'est pas encore rendu */
    public boolean isEnCours() { return dateRetour == null; }

    /** Représentation textuelle (utile pour le débogage) */
    @Override public String toString() {
        return "Emprunt [cote=" + cote + ", num=" + num + ", dateEmprunt=" + dateEmprunt + ", dateRetour=" + dateRetour + "]";
    }
}
