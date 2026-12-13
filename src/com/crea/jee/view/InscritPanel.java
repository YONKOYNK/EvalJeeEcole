package com.crea.jee.view;

import javax.swing.JTextField;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.InscritDAO;
import com.crea.jee.models.Inscrit;

/**
 * Onglet « Inscriptions » : affichage et ajout des inscriptions des élèves aux UV,
 * modification des notes et suppression d'inscriptions.
 * Toutes les opérations passent par {@link InscritDAO}.
 */
public class InscritPanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final InscritDAO dao = DAOFactory.getInscritDAO();

    // Champs du formulaire
    private final JTextField champCode = new JTextField(15);
    private final JTextField champNum = new JTextField(15);
    private final JTextField champNote = new JTextField(15);

    public InscritPanel() {
        super("Code UV", "N° élève", "Note");

        ajouterChamp("Code UV *", champCode);
        ajouterChamp("N° élève *", champNum);
        ajouterChamp("Note", champNote);

        ajouterBouton("Inscrire l'élève", this::ajouter);
        ajouterBouton("Modifier la note", this::modifierNote);
        ajouterBouton("Supprimer l'inscription", this::supprimer);

        actualiser();
    }

    /** Recharge la liste de toutes les inscriptions. */
    @Override
    protected void actualiser() {
        viderTableau();
        for (Inscrit i : dao.getAllInscriptions()) {
            ajouterLigne(i.getCode(), i.getNum(), i.getNote());
        }
    }

    /** Recopie l'inscription sélectionnée dans le formulaire. */
    @Override
    protected void ligneSelectionnee(int row) {
        champCode.setText(valeur(row, 0));
        champNum.setText(valeur(row, 1));
        champNote.setText(valeur(row, 2));
    }

    /**
     * Recherche une inscription dans la liste complète
     * (InscritDAO ne propose pas de recherche par élève et UV).
     * @return l'inscription trouvée, ou null
     */
    private Inscrit trouver(String num, String code) {
        for (Inscrit i : dao.getAllInscriptions()) {
            if (i.getNum().equals(num) && i.getCode().equals(code)) return i;
        }
        return null;
    }

    /** Sélectionne dans le tableau la ligne correspondant à (code, num). */
    private void selectionner(String code, String num) {
        for (int row = 0; row < model.getRowCount(); row++) {
            if (valeur(row, 0).equals(code) && valeur(row, 1).equals(num)) {
                int vue = table.convertRowIndexToView(row);
                table.setRowSelectionInterval(vue, vue);
                table.scrollRectToVisible(table.getCellRect(vue, 0, true));
                return;
            }
        }
    }

    /** Inscrit l'élève saisi à l'UV saisie (la note est facultative). */
    private void ajouter() {
        String code = texte(champCode, "Code UV");
        String num = texte(champNum, "N° élève");
        // Note facultative : null si le champ est vide
        Float note = texteOuNull(champNote) == null ? null : decimal(champNote, "Note");
        if (note != null && (note < 0 || note > 20)) {
            erreur("La note doit être comprise entre 0 et 20.");
            return;
        }
        if (trouver(num, code) != null) {
            erreur("L'élève " + num + " est déjà inscrit à l'UV " + code + ".");
            return;
        }
        dao.addInscription(new Inscrit(code, num, note));
        actualiser();

        // Vérification : l'inscription est-elle bien en base ?
        if (trouver(num, code) != null) {
            selectionner(code, num);
            succes("Élève " + num + " inscrit à l'UV " + code + ".");
        } else {
            erreur("L'inscription a échoué. Vérifiez que l'élève " + num + " et l'UV " + code + " existent." + VOIR_CONSOLE);
        }
    }

    /** Modifie la note de l'élève dans l'UV saisie. */
    private void modifierNote() {
        String code = texte(champCode, "Code UV");
        String num = texte(champNum, "N° élève");
        float note = decimal(champNote, "Note");
        if (note < 0 || note > 20) {
            erreur("La note doit être comprise entre 0 et 20.");
            return;
        }
        if (trouver(num, code) == null) {
            erreur("L'élève " + num + " n'est pas inscrit à l'UV " + code + ".");
            return;
        }
        dao.updateNote(num, code, note);
        actualiser();

        // Vérification : la note enregistrée est-elle bien la nouvelle ?
        Inscrit i = trouver(num, code);
        if (i != null && i.getNote() != null && i.getNote() == note) {
            selectionner(code, num);
            succes("Note de l'élève " + num + " en " + code + " modifiée : " + note + ".");
        } else {
            erreur("La modification de la note a échoué." + VOIR_CONSOLE);
        }
    }

    /** Supprime l'inscription de l'élève à l'UV saisie (après confirmation). */
    private void supprimer() {
        String code = texte(champCode, "Code UV");
        String num = texte(champNum, "N° élève");
        if (trouver(num, code) == null) {
            erreur("L'élève " + num + " n'est pas inscrit à l'UV " + code + ".");
            return;
        }
        if (!confirmer("Supprimer l'inscription de l'élève " + num + " à l'UV " + code + " ?")) return;

        dao.deleteInscription(num, code);
        actualiser();

        if (trouver(num, code) == null) {
            vider();
            succes("Inscription de l'élève " + num + " à l'UV " + code + " supprimée.");
        } else {
            erreur("La suppression a échoué." + VOIR_CONSOLE);
        }
    }
}
