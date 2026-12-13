package com.crea.jee.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.LivreDAO;
import com.crea.jee.models.Livre;

/**
 * Onglet « Livres » : affichage, ajout, modification et suppression des livres,
 * et gestion des prêts (prêter un livre à un élève ou le rendre).
 * Toutes les opérations passent par {@link LivreDAO}.
 */
public class LivrePanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final LivreDAO dao = DAOFactory.getLivreDAO();

    // Champs du formulaire
    private final JTextField champCote = new JTextField(15);
    private final JTextField champEmprunteur = new JTextField(15);
    private final JTextField champTitre = new JTextField(15);
    private final JTextField champDate = new JTextField(15);
    // Filtre d'affichage du tableau
    private final JComboBox<String> filtre = new JComboBox<>(new String[] {
            "Tous les livres", "Livres disponibles", "Livres de l'emprunteur saisi" });

    public LivrePanel() {
        super("Cote", "Emprunteur (n° élève)", "Titre", "Date de prêt");

        ajouterChamp("Afficher", filtre);
        ajouterChamp("Cote *", champCote);
        ajouterChamp("Emprunteur (n° élève)", champEmprunteur);
        ajouterChamp("Titre *", champTitre);
        ajouterChamp("Date de prêt (AAAA-MM-JJ)", champDate);
        // Quand on change de filtre, on recharge le tableau
        filtre.addActionListener(e -> actualiser());

        ajouterBouton("Ajouter", this::ajouter);
        ajouterBouton("Modifier le titre", this::modifierTitre);
        ajouterBouton("Prêter / rendre", this::changerEmprunteur);
        ajouterBouton("Rechercher par cote", this::rechercher);
        ajouterBouton("Supprimer", this::supprimer);

        actualiser();
    }

    /** Recharge le tableau selon le filtre choisi. */
    @Override
    protected void actualiser() {
        List<Livre> livres;
        switch (filtre.getSelectedIndex()) {
            case 1:
                livres = dao.getLivresDisponibles();
                break;
            case 2:
                String num = texteOuNull(champEmprunteur);
                if (num == null) {
                    information("Saisissez un numéro d'élève dans « Emprunteur » puis cliquez sur Actualiser.");
                    livres = new ArrayList<>();
                } else {
                    livres = dao.getLivresPretes(num);
                    information(livres.size() + " livre(s) emprunté(s) par l'élève " + num + ".");
                }
                break;
            default:
                livres = dao.getAllLivres();
        }
        viderTableau();
        for (Livre l : livres) {
            ajouterLigne(l.getCote(), l.getNum(), l.getTitre(), l.getDatePret());
        }
    }

    /** Recopie le livre sélectionné dans le formulaire. */
    @Override
    protected void ligneSelectionnee(int row) {
        champCote.setText(valeur(row, 0));
        champEmprunteur.setText(valeur(row, 1));
        champTitre.setText(valeur(row, 2));
        champDate.setText(valeur(row, 3));
    }

    /** Ajoute un nouveau livre à partir du formulaire. */
    private void ajouter() {
        String cote = texte(champCote, "Cote");
        Livre l = new Livre(cote, texteOuNull(champEmprunteur), texte(champTitre, "Titre"),
                dateOuNull(champDate, "Date de prêt"));

        if (dao.getLivreByCote(cote) != null) {
            erreur("Un livre avec la cote " + cote + " existe déjà.");
            return;
        }
        dao.addLivre(l);
        afficherTout();

        if (dao.getLivreByCote(cote) != null) {
            selectionnerLigne(0, cote);
            succes("Livre " + cote + " ajouté.");
        } else {
            erreur("L'ajout a échoué. Si un emprunteur est indiqué, vérifiez que cet élève existe." + VOIR_CONSOLE);
        }
    }

    /** Modifie le titre du livre dont la cote est saisie. */
    private void modifierTitre() {
        String cote = texte(champCote, "Cote");
        String titre = texte(champTitre, "Titre");
        if (dao.getLivreByCote(cote) == null) {
            erreur("Aucun livre avec la cote " + cote + ".");
            return;
        }
        dao.updateTitre(cote, titre);
        actualiser();
        selectionnerLigne(0, cote);
        succes("Titre du livre " + cote + " modifié.");
    }

    /**
     * Prête le livre à l'élève saisi dans « Emprunteur ».
     * Si le champ « Emprunteur » est vide, le livre est rendu (il redevient disponible).
     */
    private void changerEmprunteur() {
        String cote = texte(champCote, "Cote");
        String num = texteOuNull(champEmprunteur);
        if (dao.getLivreByCote(cote) == null) {
            erreur("Aucun livre avec la cote " + cote + ".");
            return;
        }
        dao.updateEmprunteur(cote, num);
        actualiser();

        // Vérification : l'emprunteur enregistré est-il bien celui demandé ?
        Livre l = dao.getLivreByCote(cote);
        if (l != null && Objects.equals(l.getNum(), num)) {
            selectionnerLigne(0, cote);
            succes(num == null ? "Livre " + cote + " rendu." : "Livre " + cote + " prêté à l'élève " + num + ".");
        } else {
            erreur("La modification a échoué. Vérifiez que l'élève " + num + " existe." + VOIR_CONSOLE);
        }
    }

    /** Recherche un livre par sa cote. */
    private void rechercher() {
        String cote = texte(champCote, "Cote");
        if (dao.getLivreByCote(cote) == null) {
            erreur("Aucun livre avec la cote " + cote + ".");
            return;
        }
        afficherTout();
        selectionnerLigne(0, cote);
        information("Livre " + cote + " trouvé.");
    }

    /** Supprime le livre dont la cote est saisie (après confirmation). */
    private void supprimer() {
        String cote = texte(champCote, "Cote");
        if (dao.getLivreByCote(cote) == null) {
            erreur("Aucun livre avec la cote " + cote + ".");
            return;
        }
        if (!confirmer("Supprimer le livre " + cote + " ?")) return;

        dao.deleteLivre(cote);
        actualiser();

        if (dao.getLivreByCote(cote) == null) {
            vider();
            succes("Livre " + cote + " supprimé.");
        } else {
            erreur("La suppression a échoué." + VOIR_CONSOLE);
        }
    }

    /** Repasse le filtre sur « Tous les livres » pour être sûr de voir la ligne recherchée. */
    private void afficherTout() {
        if (filtre.getSelectedIndex() != 0) filtre.setSelectedIndex(0); // déclenche actualiser()
        else actualiser();
    }
}
