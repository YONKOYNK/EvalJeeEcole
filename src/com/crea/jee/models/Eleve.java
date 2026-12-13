package com.crea.jee.models;

/**
 * Modèle représentant un élève (table "eleve").
 */
public class Eleve {
    /** Numéro de l'élève (clé primaire) */
    private String num;
    /** Numéro de la chambre occupée (Integer pour accepter null : élève sans chambre) */
    private Integer no;
    /** Nom de l'élève */
    private String nom;
    /** Âge de l'élève (Integer pour accepter null) */
    private Integer age;
    /** Adresse de l'élève */
    private String adresse;

    /** Constructeur vide */
    public Eleve() {}

    /** Constructeur complet */
    public Eleve(String num, Integer no, String nom, Integer age, String adresse) {
        this.num = num; this.no = no; this.nom = nom; this.age = age; this.adresse = adresse;
    }

    // --- Getters / Setters ---
    public String getNum() { return num; } public void setNum(String num) { this.num = num; }
    public Integer getNo() { return no; } public void setNo(Integer no) { this.no = no; }
    public String getNom() { return nom; } public void setNom(String nom) { this.nom = nom; }
    public Integer getAge() { return age; } public void setAge(Integer age) { this.age = age; }
    public String getAdresse() { return adresse; } public void setAdresse(String adresse) { this.adresse = adresse; }

    /** Représentation textuelle de l'élève (utile pour l'affichage et le débogage) */
    @Override public String toString() { return "Eleve [num=" + num + ", no=" + no + ", nom=" + nom + ", age=" + age + ", adresse=" + adresse + "]"; }
}
