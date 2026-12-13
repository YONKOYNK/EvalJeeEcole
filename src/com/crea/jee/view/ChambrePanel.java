package com.crea.jee.view;

import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import com.crea.jee.dao.ChambreDAO;
import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.EleveDAO;
import com.crea.jee.models.Chambre;
import com.crea.jee.models.Eleve;

/**
 * Onglet « Chambres » : affichage, ajout, modification et suppression des chambres,
 * et affectation d'un élève à une chambre (dans la limite de sa capacité).
 * Les opérations passent par {@link ChambreDAO} et {@link EleveDAO} (c'est l'élève qui porte le numéro de sa chambre).
 */
public class ChambrePanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final ChambreDAO dao = DAOFactory.getChambreDAO();
    private final EleveDAO eleveDAO = DAOFactory.getEleveDAO();

    // Champs du formulaire
    private final JTextField champNo = new JTextField(15);
    private final JTextField champPrix = new JTextField(15);
    private final JTextField champCapacite = new JTextField(15);
    private final JTextField champEleve = new JTextField(15);
    // Filtre d'affichage du tableau
    private final JComboBox<String> filtre = new JComboBox<>(new String[] { "Toutes les chambres", "Chambres avec places libres" });

    public ChambrePanel() {
        super("N° chambre", "Prix", "Capacité", "Occupants");

        ajouterChamp("Afficher", filtre);
        ajouterChamp("N° chambre *", champNo);
        ajouterChamp("Prix *", champPrix);
        ajouterChamp("Capacité (places)", champCapacite);
        ajouterChamp("Élève (n°) à affecter / retirer", champEleve);
        // Quand on change de filtre, on recharge le tableau
        filtre.addActionListener(e -> actualiser());

        ajouterBouton("Ajouter", this::ajouter);
        ajouterBouton("Modifier prix / capacité", this::modifier);
        ajouterBouton("Affecter l'élève", this::affecter);
        ajouterBouton("Retirer l'élève", this::retirer);
        ajouterBouton("Rechercher par n° chambre", this::rechercherParNo);
        ajouterBouton("Rechercher la chambre de l'élève", this::rechercherParOccupant);
        ajouterBouton("Supprimer", this::supprimer);

        actualiser();
    }

    /** Recharge le tableau selon le filtre choisi (toutes les chambres ou seulement celles qui ont de la place). */
    @Override
    protected void actualiser() {
        List<Chambre> chambres = filtre.getSelectedIndex() == 1 ? dao.getChambresAvecPlaceLibre() : dao.getAllChambres();
        viderTableau();
        for (Chambre c : chambres) {
            ajouterLigne(c.getNo(), c.getPrix(), c.getCapacite(), c.getNbOccupants() + " / " + c.getCapacite());
        }
    }

    /** Recopie la chambre sélectionnée dans le formulaire. */
    @Override
    protected void ligneSelectionnee(int row) {
        champNo.setText(valeur(row, 0));
        champPrix.setText(valeur(row, 1));
        champCapacite.setText(valeur(row, 2));
    }

    /** Ajoute une nouvelle chambre (sans occupant) à partir du formulaire. */
    private void ajouter() {
        int no = entier(champNo, "N° chambre");
        Integer capacite = entierOuNull(champCapacite, "Capacité");
        if (dao.getChambreByNo(no) != null) {
            erreur("La chambre n° " + no + " existe déjà.");
            return;
        }
        dao.addChambre(new Chambre(no, decimal(champPrix, "Prix"), capacite == null ? 1 : capacite));
        afficherTout();
        selectionnerLigne(0, String.valueOf(no));
        succes("Chambre n° " + no + " ajoutée.");
    }

    /** Modifie le prix et la capacité (jamais en dessous du nombre d'occupants). */
    private void modifier() {
        int no = entier(champNo, "N° chambre");
        Chambre c = dao.getChambreByNo(no);
        if (c == null) {
            erreur("La chambre n° " + no + " n'existe pas.");
            return;
        }
        Integer capacite = entierOuNull(champCapacite, "Capacité");
        c.setPrix(decimal(champPrix, "Prix"));
        if (capacite != null) c.setCapacite(capacite);
        if (c.getCapacite() < Math.max(1, c.getNbOccupants())) {
            erreur("La capacité doit être au moins égale à 1 et au nombre d'occupants (" + c.getNbOccupants() + ").");
            return;
        }
        dao.updateChambre(c);
        actualiser();
        selectionnerLigne(0, String.valueOf(no));
        succes("Chambre n° " + no + " modifiée.");
    }

    /** Affecte l'élève saisi à la chambre, s'il reste une place (sa place dans son ancienne chambre se libère). */
    private void affecter() {
        int no = entier(champNo, "N° chambre");
        String num = texte(champEleve, "Élève (n°)");
        Chambre c = dao.getChambreByNo(no);
        Eleve e = eleveDAO.getEleveByNum(num);
        if (c == null || e == null) {
            erreur(c == null ? "La chambre n° " + no + " n'existe pas." : "L'élève " + num + " n'existe pas.");
            return;
        }
        if (Integer.valueOf(no).equals(e.getNo())) {
            information("L'élève " + num + " occupe déjà la chambre n° " + no + ".");
            return;
        }
        if (c.isComplete()) {
            erreur("La chambre n° " + no + " est complète (" + c.getNbOccupants() + " / " + c.getCapacite() + ").");
            return;
        }
        eleveDAO.updateChambre(num, no);
        actualiser();
        selectionnerLigne(0, String.valueOf(no));
        succes("L'élève " + num + " occupe maintenant la chambre n° " + no + ".");
    }

    /** Retire l'élève saisi de sa chambre. */
    private void retirer() {
        String num = texte(champEleve, "Élève (n°)");
        Eleve e = eleveDAO.getEleveByNum(num);
        if (e == null || e.getNo() == null) {
            erreur(e == null ? "L'élève " + num + " n'existe pas." : "L'élève " + num + " n'a pas de chambre.");
            return;
        }
        eleveDAO.updateChambre(num, null);
        actualiser();
        succes("L'élève " + num + " n'a plus de chambre (place libérée dans la chambre n° " + e.getNo() + ").");
    }

    /** Recherche une chambre par son numéro. */
    private void rechercherParNo() {
        int no = entier(champNo, "N° chambre");
        Chambre c = dao.getChambreByNo(no);
        if (c == null) {
            erreur("La chambre n° " + no + " n'existe pas.");
            return;
        }
        afficherTout();
        selectionnerLigne(0, String.valueOf(no));
        information("Chambre n° " + no + " : " + c.getNbOccupants() + " occupant(s) sur " + c.getCapacite() + " place(s).");
    }

    /** Recherche la chambre occupée par l'élève saisi. */
    private void rechercherParOccupant() {
        String num = texte(champEleve, "Élève (n°)");
        Chambre c = dao.getChambreByOccupant(num);
        if (c == null) {
            erreur("L'élève " + num + " n'occupe aucune chambre.");
            return;
        }
        afficherTout();
        selectionnerLigne(0, String.valueOf(c.getNo()));
        information("L'élève " + num + " occupe la chambre n° " + c.getNo() + ".");
    }

    /** Supprime la chambre dont le numéro est saisi (après confirmation) ; ses occupants n'ont plus de chambre. */
    private void supprimer() {
        int no = entier(champNo, "N° chambre");
        Chambre c = dao.getChambreByNo(no);
        if (c == null) {
            erreur("La chambre n° " + no + " n'existe pas.");
            return;
        }
        String detail = c.isLibre() ? "" : " Ses " + c.getNbOccupants() + " occupant(s) n'auront plus de chambre.";
        if (!confirmer("Supprimer la chambre n° " + no + " ?" + detail)) return;

        dao.deleteChambre(no);
        actualiser();
        vider();
        succes("Chambre n° " + no + " supprimée.");
    }

    /** Repasse le filtre sur « Toutes les chambres » pour être sûr de voir la ligne recherchée. */
    private void afficherTout() {
        if (filtre.getSelectedIndex() != 0) filtre.setSelectedIndex(0); // déclenche actualiser()
        else actualiser();
    }
}
