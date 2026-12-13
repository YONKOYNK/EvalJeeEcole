package com.crea.jee.view;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.crea.jee.utils.DBAction;

/**
 * Fenêtre principale de l'interface graphique (Swing) du projet EcoleJEE.
 * <p>
 * Elle contient un onglet par table de la base : Élèves, Chambres, Livres, UV et Inscriptions.
 * C'est le point d'entrée de l'application : lancer cette classe avec
 * « Run As &gt; Java Application » dans Eclipse.
 * <p>
 * Architecture : la vue (package view) appelle les DAO (package dao), qui manipulent
 * les modèles (package models) et accèdent à la base via DBAction (package utils).
 */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTabbedPane onglets = new JTabbedPane();

    public MainFrame() {
        super("Gestion de l'école - EcoleJEE");

        // Un onglet par table de la base
        onglets.addTab("Élèves", new ElevePanel());
        onglets.addTab("Chambres", new ChambrePanel());
        onglets.addTab("Livres", new LivrePanel());
        onglets.addTab("UV", new UvPanel());
        onglets.addTab("Inscriptions", new InscritPanel());
        // À chaque changement d'onglet, on recharge ses données
        // (une action dans un onglet peut modifier les données d'un autre, ex : supprimer un élève)
        onglets.addChangeListener(e -> ((BasePanel) onglets.getSelectedComponent()).actualiser());
        add(onglets);

        // Fermeture de la fenêtre : on ferme proprement la connexion à la base avant de quitter
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                DBAction.DBClose();
            }
        });

        setSize(1100, 600);
        setLocationRelativeTo(null); // centre la fenêtre à l'écran
    }

    /** Point d'entrée de l'application graphique. */
    public static void main(String[] args) {
        // Swing doit être manipulé dans son propre thread (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            // Apparence native du système (macOS, Windows...)
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // En cas d'échec on garde l'apparence Swing par défaut
            }

            // 1. Connexion à la base : obligatoire avant de créer les DAO
            Exception erreur = DBAction.DBConnexion();
            if (erreur != null) {
                JOptionPane.showMessageDialog(null,
                        "Impossible de se connecter à la base de données.\n"
                                + "Vérifiez que MySQL est démarré (localhost:3306, base ecole3).\n\n"
                                + "Détail : " + erreur.getMessage(),
                        "Erreur de connexion", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }

            // 2. Affichage de la fenêtre
            new MainFrame().setVisible(true);
        });
    }
}
