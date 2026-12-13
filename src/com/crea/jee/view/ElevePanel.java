package com.crea.jee.view;

import javax.swing.JTextField;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.EleveDAO;
import com.crea.jee.models.Eleve;

/**
 * Onglet « Élèves » : affichage, ajout, modification et suppression des élèves.
 * Toutes les opérations passent par {@link EleveDAO}.
 */
public class ElevePanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final EleveDAO dao = DAOFactory.getEleveDAO();

    // Champs du formulaire
    private final JTextField champNum = new JTextField(15);
    private final JTextField champNo = new JTextField(15);
    private final JTextField champNom = new JTextField(15);
    private final JTextField champAge = new JTextField(15);
    private final JTextField champAdresse = new JTextField(15);

    public ElevePanel() {
        super("Numéro", "Chambre", "Nom", "Âge", "Adresse");

        ajouterChamp("Numéro *", champNum);
        ajouterChamp("N° chambre", champNo);
        ajouterChamp("Nom *", champNom);
        ajouterChamp("Âge", champAge);
        ajouterChamp("Adresse", champAdresse);

        ajouterBouton("Ajouter", this::ajouter);
        ajouterBouton("Modifier l'adresse", this::modifierAdresse);
        ajouterBouton("Changer le numéro", this::changerNumero);
        ajouterBouton("Rechercher par numéro", this::rechercher);
        ajouterBouton("Supprimer", this::supprimer);

        actualiser();
    }

    /** Recharge la liste de tous les élèves. */
    @Override
    protected void actualiser() {
        viderTableau();
        for (Eleve e : dao.getAllEleves()) {
            ajouterLigne(e.getNum(), e.getNo(), e.getNom(), e.getAge(), e.getAdresse());
        }
    }

    /** Recopie l'élève sélectionné dans le formulaire. */
    @Override
    protected void ligneSelectionnee(int row) {
        champNum.setText(valeur(row, 0));
        champNo.setText(valeur(row, 1));
        champNom.setText(valeur(row, 2));
        champAge.setText(valeur(row, 3));
        champAdresse.setText(valeur(row, 4));
    }

    /** Ajoute un nouvel élève à partir du formulaire. */
    private void ajouter() {
        String num = texte(champNum, "Numéro");
        Eleve e = new Eleve(num, entierOuNull(champNo, "N° chambre"), texte(champNom, "Nom"),
                entierOuNull(champAge, "Âge"), texteOuNull(champAdresse));

        if (dao.getEleveByNum(num) != null) {
            erreur("Un élève avec le numéro " + num + " existe déjà.");
            return;
        }
        dao.addEleve(e);
        actualiser();

        // Vérification : l'élève est-il bien en base ?
        if (dao.getEleveByNum(num) != null) {
            selectionnerLigne(0, num);
            succes("Élève " + num + " ajouté.");
        } else {
            erreur("L'ajout a échoué. Si une chambre est indiquée, vérifiez qu'elle existe." + VOIR_CONSOLE);
        }
    }

    /** Modifie l'adresse de l'élève dont le numéro est saisi. */
    private void modifierAdresse() {
        String num = texte(champNum, "Numéro");
        if (dao.getEleveByNum(num) == null) {
            erreur("Aucun élève avec le numéro " + num + ".");
            return;
        }
        String adresse = texteOuNull(champAdresse);
        dao.updateAdresse(num, adresse);
        actualiser();
        selectionnerLigne(0, num);
        succes("Adresse de l'élève " + num + " modifiée.");
    }

    /** Remplace le numéro de l'élève sélectionné dans le tableau par celui saisi dans le formulaire. */
    private void changerNumero() {
        String ancien = valeurSelectionnee(0);
        if (ancien == null) {
            erreur("Sélectionnez d'abord l'élève dans le tableau, puis saisissez son nouveau numéro.");
            return;
        }
        String nouveau = texte(champNum, "Numéro");
        if (nouveau.equals(ancien)) {
            erreur("Saisissez un numéro différent de l'actuel (" + ancien + ").");
            return;
        }
        if (dao.getEleveByNum(nouveau) != null) {
            erreur("Le numéro " + nouveau + " est déjà utilisé par un autre élève.");
            return;
        }
        dao.updateNum(ancien, nouveau);
        actualiser();

        if (dao.getEleveByNum(nouveau) != null) {
            selectionnerLigne(0, nouveau);
            succes("Numéro " + ancien + " remplacé par " + nouveau + ".");
        } else {
            erreur("Le changement de numéro a échoué." + VOIR_CONSOLE);
        }
    }

    /** Recherche un élève par son numéro et le sélectionne dans le tableau. */
    private void rechercher() {
        String num = texte(champNum, "Numéro");
        if (dao.getEleveByNum(num) == null) {
            erreur("Aucun élève avec le numéro " + num + ".");
            return;
        }
        actualiser();
        selectionnerLigne(0, num);
        information("Élève " + num + " trouvé.");
    }

    /** Supprime l'élève dont le numéro est saisi (après confirmation). */
    private void supprimer() {
        String num = texte(champNum, "Numéro");
        if (dao.getEleveByNum(num) == null) {
            erreur("Aucun élève avec le numéro " + num + ".");
            return;
        }
        if (!confirmer("Supprimer l'élève " + num + " ?")) return;

        dao.deleteEleve(num);
        actualiser();

        if (dao.getEleveByNum(num) == null) {
            vider();
            succes("Élève " + num + " supprimé.");
        } else {
            erreur("La suppression a échoué (l'élève est peut-être encore lié à une chambre, un livre ou une inscription)." + VOIR_CONSOLE);
        }
    }
}
