package com.crea.jee.models;

/**
 * Modèle représentant une UV, c'est-à-dire une unité de valeur ou un cours (table "uv").
 */
public class Uv {
    /** Code de l'UV (clé primaire) */
    private String code;
    /** Nombre d'heures de l'UV */
    private int nbh;
    /** Coordinateur (responsable) de l'UV */
    private String coord;

    /** Constructeur vide */
    public Uv() {}

    /** Constructeur complet */
    public Uv(String code, int nbh, String coord) { this.code = code; this.nbh = nbh; this.coord = coord; }

    // --- Getters / Setters ---
    public String getCode() { return code; } public void setCode(String code) { this.code = code; }
    public int getNbh() { return nbh; } public void setNbh(int nbh) { this.nbh = nbh; }
    public String getCoord() { return coord; } public void setCoord(String coord) { this.coord = coord; }

    /** Représentation textuelle de l'UV (utile pour l'affichage et le débogage) */
    @Override public String toString() { return "Uv [code=" + code + ", nbh=" + nbh + ", coord=" + coord + "]"; }
}
