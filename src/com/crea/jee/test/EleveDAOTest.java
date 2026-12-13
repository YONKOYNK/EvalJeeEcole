package com.crea.jee.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.EleveDAO;
import com.crea.jee.models.Eleve;
import com.crea.jee.utils.DBAction;

/**
 * Tests unitaires JUnit 5 de la classe {@link EleveDAO}.
 * Chaque test travaille sur un élève de test ("JUNIT_ELEVE") créé puis supprimé automatiquement.
 */
class EleveDAOTest {

    private static EleveDAO eleveDAO;
    // Numéro d'élève réservé aux tests
    private final String TEST_NUM = "JUNIT_ELEVE"; 

    // S'exécute UNE SEULE FOIS au tout début
    @BeforeAll
    static void setUpBeforeClass() throws Exception {
        DBAction.DBConnexion(); // Ouverture de la base via la classe du prof
        eleveDAO = DAOFactory.getEleveDAO();
    }

    // S'exécute UNE SEULE FOIS à la toute fin
    @AfterAll
    static void tearDownAfterClass() throws Exception {
        DBAction.DBClose(); // Fermeture propre
    }

    // S'exécute AVANT CHAQUE test (Indépendance des tests)
    @BeforeEach
    void setUp() throws Exception {
        // Nettoyage au cas où un test précédent aurait planté
        eleveDAO.deleteEleve(TEST_NUM); 
        
        // On insère un élève de test (sans chambre pour simplifier)
        Eleve e = new Eleve(TEST_NUM, null, "Testeur JUnit", 22, "10 Rue de Paris");
        eleveDAO.addEleve(e);
    }

    // S'exécute APRÈS CHAQUE test (Nettoyage)
    @AfterEach
    void tearDown() throws Exception {
        // On supprime l'élève de test pour laisser la base de données propre
        eleveDAO.deleteEleve(TEST_NUM);
    }

    // --- LES VRAIS TESTS ---

    /** Vérifie que l'élève de test est retrouvé avec le bon nom et le bon âge. */
    @Test
    void testGetEleveByNum() {
        Eleve e = eleveDAO.getEleveByNum(TEST_NUM);
        assertNotNull(e, "L'élève devrait exister en base");
        assertEquals("Testeur JUnit", e.getNom(), "Le nom de l'élève devrait correspondre");
        assertEquals(Integer.valueOf(22), e.getAge(), "L'âge devrait être de 22");
    }

    /** Vérifie que la modification de l'adresse est bien enregistrée en base. */
    @Test
    void testUpdateAdresse() {
        // On modifie l'adresse
        eleveDAO.updateAdresse(TEST_NUM, "20 Avenue de Lyon");
        
        // On récupère l'élève mis à jour et on vérifie
        Eleve e = eleveDAO.getEleveByNum(TEST_NUM);
        assertEquals("20 Avenue de Lyon", e.getAdresse(), "L'adresse devrait avoir été mise à jour");
    }

    /** Vérifie que la liste de tous les élèves contient au moins l'élève de test. */
    @Test
    void testGetAllEleves() {
        List<Eleve> liste = eleveDAO.getAllEleves();
        assertNotNull(liste, "La liste ne doit pas être nulle");
        assertTrue(liste.size() > 0, "La liste doit contenir au moins notre élève de test");
    }
}
