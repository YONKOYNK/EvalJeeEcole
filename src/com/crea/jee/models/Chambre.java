package com.crea.jee.models;

/**
 * Modèle représentant une chambre de la résidence (table "chambre").
 */
public class Chambre {
    /** Numéro de la chambre (clé primaire) */
    private int no;
    /** Numéro de l'élève occupant la chambre (null si la chambre est libre) */
    private String num;
    /** Prix de la chambre */
    private float prix;

    /** Constructeur vide */
    public Chambre() {}

    /** Constructeur complet */
    public Chambre(int no, String num, float prix) { this.no = no; this.num = num; this.prix = prix; }

    // --- Getters / Setters ---
    public int getNo() { return no; } public void setNo(int no) { this.no = no; }
    public String getNum() { return num; } public void setNum(String num) { this.num = num; }
    public float getPrix() { return prix; } public void setPrix(float prix) { this.prix = prix; }

    /** Représentation textuelle de la chambre (utile pour l'affichage et le débogage) */
    @Override public String toString() { return "Chambre [no=" + no + ", num=" + num + ", prix=" + prix + "]"; }
}
