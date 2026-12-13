package com.crea.jee.test;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.PreparedStatement;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.InscritDAO;
import com.crea.jee.models.Inscrit;
import com.crea.jee.utils.DBAction;

/**
 * Tests unitaires JUnit 5 de la classe {@link InscritDAO}.
 * Avant chaque test, on crée une UV, un élève et l'inscription qui les relie
 * (les clés étrangères de la table "inscrit" l'imposent), puis on supprime tout après.
 */
class InscritDAOTest {

    private static InscritDAO inscritDAO;
    // Élève et UV réservés aux tests
    private final String TEST_NUM = "JUNIT_ELEVE";
    private final String TEST_CODE = "JUNIT_UV";

    // S'exécute UNE SEULE FOIS au tout début
    @BeforeAll
    static void setUpBeforeClass() throws Exception {
        DBAction.DBConnexion();
        inscritDAO = DAOFactory.getInscritDAO();
    }

    // S'exécute UNE SEULE FOIS à la toute fin
    @AfterAll
    static void tearDownAfterClass() throws Exception {
        DBAction.DBClose();
    }

    // S'exécute AVANT CHAQUE test (Création des dépendances et de l'inscription)
    @BeforeEach
    void setUp() throws Exception {
        // 1. On s'assure que les anciennes données sont supprimées
        tearDown(); 

        // 2. On crée une fausse UV via une requête brute (car requis pour la clé étrangère)
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("INSERT INTO uv (code, nbh, coord) VALUES (?, 10, 'Prof Test')")) {
            ps.setString(1, TEST_CODE);
            ps.executeUpdate();
        }

        // 3. On crée un faux élève (requis pour la clé étrangère)
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("INSERT INTO eleve (num, nom) VALUES (?, 'Eleve Test')")) {
            ps.setString(1, TEST_NUM);
            ps.executeUpdate();
        }

        // 4. On insère l'inscription avec une note de départ (ex: 12.0)
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("INSERT INTO inscrit (code, num, note) VALUES (?, ?, 12.0)")) {
            ps.setString(1, TEST_CODE);
            ps.setString(2, TEST_NUM);
            ps.executeUpdate();
        }
    }

    // S'exécute APRÈS CHAQUE test (Nettoyage de la base)
    @AfterEach
    void tearDown() throws Exception {
        // On supprime d'abord l'inscription (elle dépend de l'élève et de l'UV)
        inscritDAO.deleteInscription(TEST_NUM, TEST_CODE);

        // Puis on supprime l'élève de test
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("DELETE FROM eleve WHERE num = ?")) {
            ps.setString(1, TEST_NUM);
            ps.executeUpdate();
        }
        
        // Puis on supprime l'UV de test
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("DELETE FROM uv WHERE code = ?")) {
            ps.setString(1, TEST_CODE);
            ps.executeUpdate();
        }
    }

    // --- LES VRAIS TESTS ---

    /** Vérifie que la note de l'inscription de test est bien mise à jour. */
    @Test
    void testUpdateNote() {
        // ACTION : On modifie la note
        inscritDAO.updateNote(TEST_NUM, TEST_CODE, 18.5f);

        // VERIFICATION : On recherche notre inscription dans la liste globale
        List<Inscrit> liste = inscritDAO.getAllInscriptions();
        boolean trouve = false;
        
        for (Inscrit i : liste) {
            if (i.getNum().equals(TEST_NUM) && i.getCode().equals(TEST_CODE)) {
                assertEquals(18.5f, i.getNote(), "La note devrait être mise à jour à 18.5");
                trouve = true;
                break;
            }
        }
        assertTrue(trouve, "L'inscription devrait toujours exister après la mise à jour");
    }

    /** Vérifie que la liste des inscriptions contient au moins l'inscription de test. */
    @Test
    void testGetAllInscriptions() {
        // ACTION : On récupère toutes les inscriptions
        List<Inscrit> liste = inscritDAO.getAllInscriptions();

        // ASSERTIONS
        assertNotNull(liste, "La liste ne doit pas être nulle");
        assertTrue(liste.size() > 0, "La liste doit contenir au moins notre inscription de test");
    }

    /** Vérifie qu'une inscription supprimée n'apparaît plus dans la liste. */
    @Test
    void testDeleteInscription() {
        // ACTION : On supprime l'inscription (test de la méthode delete)
        inscritDAO.deleteInscription(TEST_NUM, TEST_CODE);

        // VERIFICATION : On s'assure qu'elle n'est plus dans la liste
        List<Inscrit> liste = inscritDAO.getAllInscriptions();
        boolean trouve = false;
        
        for (Inscrit i : liste) {
            if (i.getNum().equals(TEST_NUM) && i.getCode().equals(TEST_CODE)) {
                trouve = true;
                break;
            }
        }
        assertFalse(trouve, "L'inscription devrait avoir été supprimée");
    }
}
