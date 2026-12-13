package com.crea.jee.models;

/**
 * Modèle représentant l'inscription d'un élève à une UV (table "inscrit").
 * Le couple (code, num) identifie une inscription.
 */
public class Inscrit {
    /** Code de l'UV */
    private String code;
    /** Numéro de l'élève inscrit */
    private String num;
    /** Note obtenue (Float pour accepter null : pas encore notée) */
    private Float note;

    /** Constructeur vide */
    public Inscrit() {}

    /** Constructeur complet */
    public Inscrit(String code, String num, Float note) { this.code = code; this.num = num; this.note = note; }

    // --- Getters / Setters ---
    public String getCode() { return code; } public void setCode(String code) { this.code = code; }
    public String getNum() { return num; } public void setNum(String num) { this.num = num; }
    public Float getNote() { return note; } public void setNote(Float note) { this.note = note; }

    /** Représentation textuelle de l'inscription (utile pour l'affichage et le débogage) */
    @Override public String toString() { return "Inscrit [code=" + code + ", num=" + num + ", note=" + note + "]"; }
}
