package com.crea.jee.view;

import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.UvDAO;
import com.crea.jee.models.Uv;

/**
 * Onglet « UV » : affichage, ajout, modification et suppression des UV.
 * Toutes les opérations passent par {@link UvDAO}.
 */
public class UvPanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final UvDAO dao = DAOFactory.getUvDAO();

    // Champs du formulaire
    private final JTextField champCode = new JTextField(15);
    private final JTextField champNbh = new JTextField(15);
    private final JTextField champCoord = new JTextField(15);
    private final JTextField champSeuil = new JTextField(15);
    // Filtre d'affichage du tableau
    private final JComboBox<String> filtre = new JComboBox<>(new String[] {
            "Toutes les UV", "UV de plus de N heures" });

    public UvPanel() {
        super("Code", "Nombre d'heures", "Coordinateur");

        ajouterChamp("Afficher", filtre);
        ajouterChamp("N (heures)", champSeuil);
        ajouterChamp("Code *", champCode);
        ajouterChamp("Nombre d'heures *", champNbh);
        ajouterChamp("Coordinateur", champCoord);
        // Quand on change de filtre, on recharge le tableau
        filtre.addActionListener(e -> actualiser());

        ajouterBouton("Ajouter", this::ajouter);
        ajouterBouton("Modifier le nombre d'heures", this::modifierNbh);
        ajouterBouton("Modifier le coordinateur", this::modifierCoord);
        ajouterBouton("Rechercher par code", this::rechercher);
        ajouterBouton("Supprimer", this::supprimer);

        actualiser();
    }

    /** Recharge le tableau selon le filtre choisi. */
    @Override
    protected void actualiser() {
        List<Uv> uvs;
        if (filtre.getSelectedIndex() == 1) {
            Integer seuil;
            try {
                seuil = entierOuNull(champSeuil, "N (heures)");
            } catch (IllegalArgumentException ex) {
                seuil = null;
            }
            if (seuil == null) {
                information("Saisissez un nombre d'heures dans « N (heures) » puis cliquez sur Actualiser.");
                uvs = dao.getAllUv();
            } else {
                uvs = dao.getUvByNbhSup(seuil);
                information(uvs.size() + " UV de plus de " + seuil + " heures.");
            }
        } else {
            uvs = dao.getAllUv();
        }
        viderTableau();
        for (Uv uv : uvs) {
            ajouterLigne(uv.getCode(), uv.getNbh(), uv.getCoord());
        }
    }

    /** Recopie l'UV sélectionnée dans le formulaire. */
    @Override
    protected void ligneSelectionnee(int row) {
        champCode.setText(valeur(row, 0));
        champNbh.setText(valeur(row, 1));
        champCoord.setText(valeur(row, 2));
    }

    /** Ajoute une nouvelle UV à partir du formulaire. */
    private void ajouter() {
        String code = texte(champCode, "Code");
        Uv uv = new Uv(code, entier(champNbh, "Nombre d'heures"), texteOuNull(champCoord));

        if (dao.getUvByCode(code) != null) {
            erreur("Une UV avec le code " + code + " existe déjà.");
            return;
        }
        dao.addUv(uv);
        if (filtre.getSelectedIndex() != 0) filtre.setSelectedIndex(0); // déclenche actualiser()
        else actualiser();

        // Vérification : l'UV est-elle bien en base ?
        if (dao.getUvByCode(code) != null) {
            selectionnerLigne(0, code);
            succes("UV " + code + " ajoutée.");
        } else {
            erreur("L'ajout de l'UV a échoué." + VOIR_CONSOLE);
        }
    }

    /** Modifie le nombre d'heures de l'UV dont le code est saisi. */
    private void modifierNbh() {
        String code = texte(champCode, "Code");
        int nbh = entier(champNbh, "Nombre d'heures");
        if (dao.getUvByCode(code) == null) {
            erreur("Aucune UV avec le code " + code + ".");
            return;
        }
        dao.updateNbh(code, nbh);
        actualiser();

        Uv uv = dao.getUvByCode(code);
        if (uv != null && uv.getNbh() == nbh) {
            selectionnerLigne(0, code);
            succes("Nombre d'heures de l'UV " + code + " modifié.");
        } else {
            erreur("La modification a échoué." + VOIR_CONSOLE);
        }
    }

    /** Modifie le coordinateur de l'UV dont le code est saisi. */
    private void modifierCoord() {
        String code = texte(champCode, "Code");
        String coord = texteOuNull(champCoord);
        if (dao.getUvByCode(code) == null) {
            erreur("Aucune UV avec le code " + code + ".");
            return;
        }
        dao.updateCoord(code, coord);
        actualiser();
        selectionnerLigne(0, code);
        succes("Coordinateur de l'UV " + code + " modifié.");
    }

    /** Recherche une UV par son code. */
    private void rechercher() {
        String code = texte(champCode, "Code");
        if (dao.getUvByCode(code) == null) {
            erreur("Aucune UV avec le code " + code + ".");
            return;
        }
        if (filtre.getSelectedIndex() != 0) filtre.setSelectedIndex(0); // déclenche actualiser()
        else actualiser();
        selectionnerLigne(0, code);
        information("UV " + code + " trouvée.");
    }

    /** Supprime l'UV dont le code est saisi (après confirmation). */
    private void supprimer() {
        String code = texte(champCode, "Code");
        if (dao.getUvByCode(code) == null) {
            erreur("Aucune UV avec le code " + code + ".");
            return;
        }
        if (!confirmer("Supprimer l'UV " + code + " ?\nLes inscriptions des élèves à cette UV peuvent aussi être supprimées.")) return;

        dao.deleteUv(code);
        actualiser();

        if (dao.getUvByCode(code) == null) {
            vider();
            succes("UV " + code + " supprimée.");
        } else {
            erreur("La suppression a échoué (des élèves sont peut-être encore inscrits à cette UV)." + VOIR_CONSOLE);
        }
    }
}
