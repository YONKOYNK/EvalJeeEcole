package com.crea.jee.view;

import java.util.List;
import java.util.Objects;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.ChambreDAO;
import com.crea.jee.models.Chambre;

/**
 * Onglet « Chambres » : affichage, ajout, modification et suppression des chambres,
 * et attribution d'une chambre à un élève.
 * Toutes les opérations passent par {@link ChambreDAO}.
 */
public class ChambrePanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final ChambreDAO dao = DAOFactory.getChambreDAO();

    // Champs du formulaire
    private final JTextField champNo = new JTextField(15);
    private final JTextField champOccupant = new JTextField(15);
    private final JTextField champPrix = new JTextField(15);
    // Filtre d'affichage du tableau
    private final JComboBox<String> filtre = new JComboBox<>(new String[] { "Toutes les chambres", "Chambres libres" });

    public ChambrePanel() {
        super("N° chambre", "Occupant (n° élève)", "Prix");

        ajouterChamp("Afficher", filtre);
        ajouterChamp("N° chambre *", champNo);
        ajouterChamp("Occupant (n° élève)", champOccupant);
        ajouterChamp("Prix *", champPrix);
        // Quand on change de filtre, on recharge le tableau
        filtre.addActionListener(e -> actualiser());

        ajouterBouton("Ajouter", this::ajouter);
        ajouterBouton("Modifier le prix", this::modifierPrix);
        ajouterBouton("Attribuer / libérer", this::changerOccupant);
        ajouterBouton("Rechercher par n° chambre", this::rechercherParNo);
        ajouterBouton("Rechercher par occupant", this::rechercherParOccupant);
        ajouterBouton("Supprimer", this::supprimer);

        actualiser();
    }

    /** Recharge le tableau selon le filtre choisi (toutes les chambres ou seulement les libres). */
    @Override
    protected void actualiser() {
        List<Chambre> chambres = filtre.getSelectedIndex() == 1 ? dao.getChambresNonOccupees() : dao.getAllChambres();
        viderTableau();
        for (Chambre c : chambres) {
            ajouterLigne(c.getNo(), c.getNum(), c.getPrix());
        }
    }

    /** Recopie la chambre sélectionnée dans le formulaire. */
    @Override
    protected void ligneSelectionnee(int row) {
        champNo.setText(valeur(row, 0));
        champOccupant.setText(valeur(row, 1));
        champPrix.setText(valeur(row, 2));
    }

    /** Ajoute une nouvelle chambre à partir du formulaire. */
    private void ajouter() {
        int no = entier(champNo, "N° chambre");
        Chambre c = new Chambre(no, texteOuNull(champOccupant), decimal(champPrix, "Prix"));

        if (dao.getChambreByNo(no) != null) {
            erreur("La chambre n° " + no + " existe déjà.");
            return;
        }
        dao.addChambre(c);
        afficherTout();

        if (dao.getChambreByNo(no) != null) {
            selectionnerLigne(0, String.valueOf(no));
            succes("Chambre n° " + no + " ajoutée.");
        } else {
            erreur("L'ajout a échoué. Si un occupant est indiqué, vérifiez que cet élève existe." + VOIR_CONSOLE);
        }
    }

    /** Modifie le prix de la chambre dont le numéro est saisi. */
    private void modifierPrix() {
        int no = entier(champNo, "N° chambre");
        float prix = decimal(champPrix, "Prix");
        if (dao.getChambreByNo(no) == null) {
            erreur("La chambre n° " + no + " n'existe pas.");
            return;
        }
        dao.updatePrix(no, prix);
        actualiser();
        selectionnerLigne(0, String.valueOf(no));
        succes("Prix de la chambre n° " + no + " modifié.");
    }

    /**
     * Attribue la chambre à l'élève saisi dans « Occupant ».
     * Si le champ « Occupant » est vide, la chambre est libérée.
     */
    private void changerOccupant() {
        int no = entier(champNo, "N° chambre");
        String occupant = texteOuNull(champOccupant);
        if (dao.getChambreByNo(no) == null) {
            erreur("La chambre n° " + no + " n'existe pas.");
            return;
        }
        dao.updateOccupant(no, occupant);
        actualiser();

        // Vérification : l'occupant enregistré est-il bien celui demandé ?
        Chambre c = dao.getChambreByNo(no);
        if (c != null && Objects.equals(c.getNum(), occupant)) {
            selectionnerLigne(0, String.valueOf(no));
            succes(occupant == null ? "Chambre n° " + no + " libérée." : "Chambre n° " + no + " attribuée à l'élève " + occupant + ".");
        } else {
            erreur("La modification a échoué. Vérifiez que l'élève existe et n'occupe pas déjà une autre chambre." + VOIR_CONSOLE);
        }
    }

    /** Recherche une chambre par son numéro. */
    private void rechercherParNo() {
        int no = entier(champNo, "N° chambre");
        if (dao.getChambreByNo(no) == null) {
            erreur("La chambre n° " + no + " n'existe pas.");
            return;
        }
        afficherTout();
        selectionnerLigne(0, String.valueOf(no));
        information("Chambre n° " + no + " trouvée.");
    }

    /** Recherche la chambre occupée par l'élève saisi dans « Occupant ». */
    private void rechercherParOccupant() {
        String occupant = texte(champOccupant, "Occupant (n° élève)");
        Chambre c = dao.getChambreByOccupant(occupant);
        if (c == null) {
            erreur("L'élève " + occupant + " n'occupe aucune chambre.");
            return;
        }
        afficherTout();
        selectionnerLigne(0, String.valueOf(c.getNo()));
        information("L'élève " + occupant + " occupe la chambre n° " + c.getNo() + ".");
    }

    /** Supprime la chambre dont le numéro est saisi (après confirmation). */
    private void supprimer() {
        int no = entier(champNo, "N° chambre");
        if (dao.getChambreByNo(no) == null) {
            erreur("La chambre n° " + no + " n'existe pas.");
            return;
        }
        if (!confirmer("Supprimer la chambre n° " + no + " ?")) return;

        dao.deleteChambre(no);
        actualiser();

        if (dao.getChambreByNo(no) == null) {
            vider();
            succes("Chambre n° " + no + " supprimée.");
        } else {
            erreur("La suppression a échoué (la chambre est peut-être encore liée à un élève)." + VOIR_CONSOLE);
        }
    }

    /** Repasse le filtre sur « Toutes les chambres » pour être sûr de voir la ligne recherchée. */
    private void afficherTout() {
        if (filtre.getSelectedIndex() != 0) filtre.setSelectedIndex(0); // déclenche actualiser()
        else actualiser();
    }
}
