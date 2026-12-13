package com.crea.jee.models;

/**
 * Modèle représentant une chambre de la résidence (table "chambre").
 * <p>
 * Une chambre peut accueillir plusieurs élèves, dans la limite de sa capacité (relation 1-N) :
 * c'est l'élève qui porte le numéro de sa chambre (colonne {@code eleve.no}).
 */
public class Chambre {
    /** Numéro de la chambre (clé primaire) */
    private int no;
    /** Prix de la chambre */
    private float prix;
    /** Nombre maximum d'occupants (1 = chambre individuelle) */
    private int capacite = 1;
    /** Nombre d'élèves qui occupent la chambre (calculé par le DAO, pas une colonne de la table) */
    private int nbOccupants;

    /** Constructeur vide */
    public Chambre() {}

    /** Constructeur d'une chambre individuelle (capacité 1) */
    public Chambre(int no, float prix) { this(no, prix, 1); }

    /** Constructeur complet */
    public Chambre(int no, float prix, int capacite) { this.no = no; this.prix = prix; this.capacite = capacite; }

    // --- Getters / Setters ---
    public int getNo() { return no; } public void setNo(int no) { this.no = no; }
    public float getPrix() { return prix; } public void setPrix(float prix) { this.prix = prix; }
    public int getCapacite() { return capacite; } public void setCapacite(int capacite) { this.capacite = capacite; }
    public int getNbOccupants() { return nbOccupants; } public void setNbOccupants(int nbOccupants) { this.nbOccupants = nbOccupants; }

    /** @return le nombre de places encore libres */
    public int getPlacesLibres() { return Math.max(0, capacite - nbOccupants); }

    /** @return true si la chambre n'a aucun occupant */
    public boolean isLibre() { return nbOccupants == 0; }

    /** @return true si la capacité est atteinte : plus personne ne peut y être affecté */
    public boolean isComplete() { return nbOccupants >= capacite; }

    /** Représentation textuelle de la chambre (utile pour l'affichage et le débogage) */
    @Override public String toString() {
        return "Chambre [no=" + no + ", prix=" + prix + ", capacite=" + capacite + ", nbOccupants=" + nbOccupants + "]";
    }
}
