package com.crea.jee.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Classe mère de tous les onglets de l'interface graphique.
 * <p>
 * Elle construit la mise en page commune à tous les onglets :
 * <ul>
 *   <li>au centre : un tableau qui affiche les données de la table ;</li>
 *   <li>à droite : un formulaire de saisie et les boutons d'action ;</li>
 *   <li>en bas : une barre de statut qui affiche le résultat de la dernière action.</li>
 * </ul>
 * Elle fournit aussi des méthodes utilitaires (lecture et contrôle des champs, messages).
 * Chaque onglet n'a donc plus qu'à déclarer ses champs, ses boutons et la façon de charger ses données.
 */
public abstract class BasePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // Modèle du tableau : contient les lignes affichées
    protected final DefaultTableModel model;
    // Tableau affiché à l'écran
    protected final JTable table;

    // Formulaire de saisie (une ligne = un libellé + un champ)
    private final JPanel formulaire = new JPanel(new GridBagLayout());
    // Boutons propres à chaque onglet (Ajouter, Modifier, Supprimer...)
    private final JPanel boutons = new JPanel(new GridLayout(0, 1, 5, 5));
    // Barre de statut en bas de l'onglet
    private final JLabel statut = new JLabel(" ");
    // Liste des champs de texte, pour pouvoir tous les vider d'un coup
    private final List<JTextField> champs = new ArrayList<>();
    // Numéro de la prochaine ligne du formulaire
    private int ligneFormulaire = 0;

    /**
     * @param colonnes titres des colonnes du tableau
     */
    protected BasePanel(String... colonnes) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Tableau (non modifiable directement : on passe par le formulaire) ---
        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true); // tri en cliquant sur l'en-tête d'une colonne
        // Quand on clique sur une ligne, on recopie ses valeurs dans le formulaire
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                // convertRowIndexToModel : la ligne affichée peut différer de la ligne du modèle si le tableau est trié
                ligneSelectionnee(table.convertRowIndexToModel(table.getSelectedRow()));
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Boutons communs à tous les onglets ---
        JPanel boutonsCommuns = new JPanel(new GridLayout(1, 2, 5, 5));
        JButton actualiser = new JButton("Actualiser");
        actualiser.addActionListener(e -> actualiser());
        JButton vider = new JButton("Vider le formulaire");
        vider.addActionListener(e -> vider());
        boutonsCommuns.add(actualiser);
        boutonsCommuns.add(vider);

        // --- Colonne de droite : formulaire + boutons ---
        formulaire.setBorder(BorderFactory.createTitledBorder("Formulaire"));
        boutons.setBorder(BorderFactory.createTitledBorder("Actions"));
        JPanel contenu = new JPanel(new BorderLayout(0, 10));
        contenu.add(formulaire, BorderLayout.NORTH);
        contenu.add(boutons, BorderLayout.CENTER);
        contenu.add(boutonsCommuns, BorderLayout.SOUTH);
        // On place le tout en haut (NORTH) pour que les boutons gardent leur taille normale
        JPanel droite = new JPanel(new BorderLayout());
        droite.add(contenu, BorderLayout.NORTH);
        add(droite, BorderLayout.EAST);

        // --- Barre de statut ---
        add(statut, BorderLayout.SOUTH);
    }

    // =====================================================================
    // Méthodes à écrire dans chaque onglet
    // =====================================================================

    /** Recharge les données de la base dans le tableau. */
    protected abstract void actualiser();

    /**
     * Appelée quand l'utilisateur clique sur une ligne du tableau.
     * @param row numéro de la ligne dans le modèle du tableau
     */
    protected abstract void ligneSelectionnee(int row);

    // =====================================================================
    // Construction du formulaire et des boutons
    // =====================================================================

    /** Ajoute une ligne « libellé + champ » au formulaire. */
    protected void ajouterChamp(String libelle, JComponent champ) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = ligneFormulaire++;
        c.insets = new Insets(3, 3, 3, 3);
        c.anchor = GridBagConstraints.WEST;
        // Colonne 0 : le libellé
        c.gridx = 0;
        formulaire.add(new JLabel(libelle), c);
        // Colonne 1 : le champ, qui prend toute la largeur restante
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        formulaire.add(champ, c);
        if (champ instanceof JTextField) champs.add((JTextField) champ);
    }

    /**
     * Ajoute un bouton d'action.
     * Les erreurs de saisie (champ vide, nombre invalide...) et les erreurs SQL sont interceptées
     * ici et affichées à l'utilisateur dans une boîte de dialogue.
     */
    protected void ajouterBouton(String texte, Runnable action) {
        JButton bouton = new JButton(texte);
        bouton.addActionListener(e -> {
            try {
                action.run();
            } catch (IllegalArgumentException ex) {
                erreur(ex.getMessage());
            } catch (com.crea.jee.dao.DAOException ex) {
                // erreur SQL remontée par un DAO (contrainte non respectée, base arrêtée...)
                erreur(ex.getMessage());
            }
        });
        boutons.add(bouton);
    }

    /** Vide tous les champs du formulaire et désélectionne le tableau. */
    protected void vider() {
        for (JTextField champ : champs) champ.setText("");
        table.clearSelection();
        statut.setText(" ");
    }

    // =====================================================================
    // Gestion du tableau
    // =====================================================================

    /** Vide le tableau avant de le remplir à nouveau. */
    protected void viderTableau() {
        model.setRowCount(0);
    }

    /** Ajoute une ligne au tableau (les valeurs null sont affichées comme des cases vides). */
    protected void ajouterLigne(Object... valeurs) {
        for (int i = 0; i < valeurs.length; i++) {
            if (valeurs[i] == null) valeurs[i] = "";
        }
        model.addRow(valeurs);
    }

    /** @return la valeur d'une case du tableau sous forme de texte ("" si vide) */
    protected String valeur(int row, int col) {
        Object o = model.getValueAt(row, col);
        return o == null ? "" : o.toString();
    }

    /** @return la valeur de la colonne col pour la ligne sélectionnée, ou null si aucune ligne n'est sélectionnée */
    protected String valeurSelectionnee(int col) {
        int vue = table.getSelectedRow();
        if (vue < 0) return null;
        return valeur(table.convertRowIndexToModel(vue), col);
    }

    /**
     * Sélectionne (et fait défiler jusqu'à) la ligne dont la colonne col vaut la valeur donnée.
     * @return true si la ligne a été trouvée dans le tableau
     */
    protected boolean selectionnerLigne(int col, String valeur) {
        for (int row = 0; row < model.getRowCount(); row++) {
            if (valeur(row, col).equals(valeur)) {
                int vue = table.convertRowIndexToView(row);
                table.setRowSelectionInterval(vue, vue);
                table.scrollRectToVisible(table.getCellRect(vue, 0, true));
                return true;
            }
        }
        return false;
    }

    // =====================================================================
    // Lecture et contrôle des champs du formulaire
    // =====================================================================

    /** Lit un champ texte obligatoire (erreur s'il est vide). */
    protected String texte(JTextField champ, String nom) {
        String v = champ.getText().trim();
        if (v.isEmpty()) throw new IllegalArgumentException("Le champ « " + nom + " » est obligatoire.");
        return v;
    }

    /** Lit un champ texte facultatif (null s'il est vide). */
    protected String texteOuNull(JTextField champ) {
        String v = champ.getText().trim();
        return v.isEmpty() ? null : v;
    }

    /** Lit un nombre entier obligatoire. */
    protected int entier(JTextField champ, String nom) {
        return convertirEntier(texte(champ, nom), nom);
    }

    /** Lit un nombre entier facultatif (null si le champ est vide). */
    protected Integer entierOuNull(JTextField champ, String nom) {
        String v = texteOuNull(champ);
        return v == null ? null : convertirEntier(v, nom);
    }

    /** Lit un nombre décimal obligatoire (la virgule et le point sont acceptés). */
    protected float decimal(JTextField champ, String nom) {
        String v = texte(champ, nom).replace(',', '.');
        try {
            return Float.parseFloat(v);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Le champ « " + nom + " » doit être un nombre (ex : 12.5).");
        }
    }

    /** Lit une date facultative au format AAAA-MM-JJ (null si le champ est vide). */
    protected Date dateOuNull(JTextField champ, String nom) {
        String v = texteOuNull(champ);
        if (v == null) return null;
        try {
            return Date.valueOf(v);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Le champ « " + nom + " » doit être une date au format AAAA-MM-JJ (ex : 2026-10-05).");
        }
    }

    private int convertirEntier(String v, String nom) {
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Le champ « " + nom + " » doit être un nombre entier.");
        }
    }

    // =====================================================================
    // Messages à l'utilisateur
    // =====================================================================

    /** Affiche un message de réussite (en vert) dans la barre de statut. */
    protected void succes(String message) {
        statut.setForeground(new Color(0, 128, 0));
        statut.setText(message);
    }

    /** Affiche un message d'erreur (en rouge) dans la barre de statut et dans une boîte de dialogue. */
    protected void erreur(String message) {
        statut.setForeground(Color.RED);
        statut.setText(message);
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    /** Affiche une information neutre dans la barre de statut. */
    protected void information(String message) {
        statut.setForeground(Color.DARK_GRAY);
        statut.setText(message);
    }

    /** Demande une confirmation (Oui / Non) à l'utilisateur. */
    protected boolean confirmer(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /**
     * Les DAO n'indiquent pas si une requête a échoué (ils affichent seulement l'erreur dans la console).
     * Après chaque action, on relit donc la base pour vérifier le résultat ; si ce n'est pas le cas,
     * on affiche ce message générique.
     */
    protected static final String VOIR_CONSOLE = "\n(Le détail de l'erreur SQL est affiché dans la console d'Eclipse.)";
}
