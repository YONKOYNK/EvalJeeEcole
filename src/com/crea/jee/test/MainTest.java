package com.crea.jee.test;

import com.crea.jee.dao.*;
import com.crea.jee.models.*;
import com.crea.jee.utils.DBAction;

/**
 * Programme de test manuel (méthode main) : exécute un scénario complet
 * sur les DAO et affiche le résultat de chaque étape dans la console.
 * Contrairement aux tests JUnit, il n'y a pas d'assertions : on vérifie à l'œil.
 */
public class MainTest {
    public static void main(String[] args) {
        
        System.out.println("Tentative de connexion à la base...");
        Exception e = DBAction.DBConnexion(); // 1. OBLIGATOIRE : Appel de la méthode du prof
        // DBConnexion renvoie null si tout va bien, sinon l'exception : on arrête le programme
        if (e != null) {
            System.err.println("Impossible de se connecter : " + e.getMessage());
            return;
        }
        System.out.println("Connexion réussie !");

        // 2. Initialisation des DAOs 
        EleveDAO eleveDAO = DAOFactory.getEleveDAO();
        ChambreDAO chambreDAO = DAOFactory.getChambreDAO();
        LivreDAO livreDAO = DAOFactory.getLivreDAO();
        UvDAO uvDAO = DAOFactory.getUvDAO();
        InscritDAO inscritDAO = DAOFactory.getInscritDAO();

        System.out.println("=========================================");
        System.out.println("      DÉBUT DES TESTS DU PROJET JEE      ");
        System.out.println("=========================================\n");

        try {
            // Création d'une chambre libre n° 999
            System.out.println("--- 1. Tests sur les CHAMBRES ---");
            Chambre c1 = new Chambre(999, null, 150.5f);
            chambreDAO.addChambre(c1);
            System.out.println("[OK] Chambre 999 ajoutée.");

            // Création d'un élève lié à la chambre 999, puis affectation de la chambre à cet élève
            System.out.println("\n--- 2. Tests sur les ÉLÈVES ---");
            Eleve e1 = new Eleve("TEST001", 999, "Marc Test", 25, "123 Rue du Code");
            eleveDAO.addEleve(e1);
            System.out.println("[OK] Élève TEST001 ajouté.");
            
            chambreDAO.updateOccupant(999, "TEST001");
            System.out.println("[OK] Chambre 999 assignée.");

            // Mises à jour sur des données déjà présentes en base (UV "JAVA_Grp1", élève "AGUE001")
            System.out.println("\n--- 3. Tests sur UV et INSCRIT ---");
            uvDAO.updateNbh("JAVA_Grp1", 40);
            System.out.println("[OK] Heures de JAVA_Grp1 mises à jour.");

            inscritDAO.updateNote("AGUE001", "JAVA_Grp1", 18.0f);
            System.out.println("[OK] Requête de mise à jour de note exécutée.");

            // Suppression des données de test, dans l'ordre imposé par les clés étrangères
            System.out.println("\n--- 4. Tests de SUPPRESSION ---");
            chambreDAO.updateOccupant(999, null); // Libérer avant suppression
            eleveDAO.deleteEleve("TEST001");
            System.out.println("[OK] Élève TEST001 supprimé.");
            
            chambreDAO.deleteChambre(999);
            System.out.println("[OK] Chambre 999 supprimée.");

        } catch (Exception ex) {
            System.err.println("Erreur lors des tests : " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            // Le bloc finally s'exécute toujours, même en cas d'erreur : la connexion est toujours fermée
            System.out.println("\nFermeture de la connexion...");
            DBAction.DBClose(); // 3. OBLIGATOIRE : Appel de la fermeture du prof
            System.out.println("Connexion fermée. Fin du programme.");
        }
    }
}
