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
    /** Intitulé (nom complet) de l'UV, facultatif */
    private String intitule;
    /** Crédits ECTS obtenus en validant l'UV, facultatif */
    private Integer credits;
    /** Nombre maximum d'élèves inscrits ; null = pas de limite */
    private Integer capacite;
    /** Nombre d'élèves inscrits (calculé par le DAO, pas une colonne de la table) */
    private int nbInscrits;

    /** Constructeur vide */
    public Uv() {}

    /** Constructeur avec les colonnes d'origine (code, heures, coordinateur) : intitulé, crédits et capacité vides */
    public Uv(String code, int nbh, String coord) { this.code = code; this.nbh = nbh; this.coord = coord; }

    /** Constructeur complet */
    public Uv(String code, int nbh, String coord, String intitule, Integer credits, Integer capacite) {
        this(code, nbh, coord);
        this.intitule = intitule; this.credits = credits; this.capacite = capacite;
    }

    // --- Getters / Setters ---
    public String getCode() { return code; } public void setCode(String code) { this.code = code; }
    public int getNbh() { return nbh; } public void setNbh(int nbh) { this.nbh = nbh; }
    public String getCoord() { return coord; } public void setCoord(String coord) { this.coord = coord; }
    public String getIntitule() { return intitule; } public void setIntitule(String intitule) { this.intitule = intitule; }
    public Integer getCredits() { return credits; } public void setCredits(Integer credits) { this.credits = credits; }
    public Integer getCapacite() { return capacite; } public void setCapacite(Integer capacite) { this.capacite = capacite; }
    public int getNbInscrits() { return nbInscrits; } public void setNbInscrits(int nbInscrits) { this.nbInscrits = nbInscrits; }

    /** @return le nombre de places encore libres, ou null si la capacité n'est pas limitée */
    public Integer getPlacesRestantes() { return capacite == null ? null : Math.max(0, capacite - nbInscrits); }

    /** @return true si l'UV a une capacité et qu'elle est atteinte : plus aucune inscription possible */
    public boolean isComplete() { return capacite != null && nbInscrits >= capacite; }

    /** Représentation textuelle de l'UV (utile pour l'affichage et le débogage) */
    @Override public String toString() {
        return "Uv [code=" + code + ", nbh=" + nbh + ", coord=" + coord + ", intitule=" + intitule
                + ", credits=" + credits + ", capacite=" + capacite + ", nbInscrits=" + nbInscrits + "]";
    }
}
