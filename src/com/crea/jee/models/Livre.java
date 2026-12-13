package com.crea.jee.models;
import java.sql.Date;

/**
 * Modèle représentant un livre de la bibliothèque (table "livre").
 */
public class Livre {
    /** Cote du livre (clé primaire) */
    private String cote;
    /** Numéro de l'élève emprunteur (null si le livre est disponible) */
    private String num;
    /** Titre du livre */
    private String titre;
    /** Date du prêt (java.sql.Date pour correspondre au type DATE de la base) */
    private Date datePret;

    /** Constructeur vide */
    public Livre() {}

    /** Constructeur complet */
    public Livre(String cote, String num, String titre, Date datePret) { this.cote = cote; this.num = num; this.titre = titre; this.datePret = datePret; }

    // --- Getters / Setters ---
    public String getCote() { return cote; } public void setCote(String cote) { this.cote = cote; }
    public String getNum() { return num; } public void setNum(String num) { this.num = num; }
    public String getTitre() { return titre; } public void setTitre(String titre) { this.titre = titre; }
    public Date getDatePret() { return datePret; } public void setDatePret(Date datePret) { this.datePret = datePret; }

    /** Représentation textuelle du livre (utile pour l'affichage et le débogage) */
    @Override public String toString() { return "Livre [cote=" + cote + ", num=" + num + ", titre=" + titre + ", datePret=" + datePret + "]"; }
}
