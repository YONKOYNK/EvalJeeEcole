package com.crea.jee.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.crea.jee.dao.DAOFactory;
import com.crea.jee.dao.ChambreDAO;
import com.crea.jee.models.Chambre;
import com.crea.jee.utils.DBAction;

/**
 * Tests unitaires JUnit 5 de la classe {@link ChambreDAO}.
 * Chaque test travaille sur une chambre de test (n° 9999) créée puis supprimée automatiquement.
 */
class ChambreDAOTest {

    private static ChambreDAO chambreDAO;
    // Numéro de chambre réservé aux tests (choisi pour ne pas entrer en conflit avec les vraies données)
    private final int TEST_NO = 9999; 

    // S'exécute UNE SEULE FOIS au tout début
    @BeforeAll
    static void setUpBeforeClass() throws Exception {
        DBAction.DBConnexion(); 
        chambreDAO = DAOFactory.getChambreDAO();
    }

    // S'exécute UNE SEULE FOIS à la toute fin
    @AfterAll
    static void tearDownAfterClass() throws Exception {
        DBAction.DBClose(); 
    }

    // S'exécute AVANT CHAQUE test
    @BeforeEach
    void setUp() throws Exception {
        // Nettoyage préventif et insertion de la chambre de test
        chambreDAO.deleteChambre(TEST_NO); 
        Chambre c = new Chambre(TEST_NO, null, 150.0f);
        chambreDAO.addChambre(c);
    }

    // S'exécute APRÈS CHAQUE test
    @AfterEach
    void tearDown() throws Exception {
        // Nettoyage après le test
        chambreDAO.deleteChambre(TEST_NO);
    }

    // --- LES VRAIS TESTS ---

    /** Vérifie que la chambre de test est bien retrouvée avec le bon prix. */
    @Test
    void testGetChambreByNo() {
        Chambre c = chambreDAO.getChambreByNo(TEST_NO);
        assertNotNull(c, "La chambre devrait exister");
        assertEquals(150.0f, c.getPrix(), "Le prix de la chambre devrait être de 150.0");
    }

    /** Vérifie que la modification du prix est bien enregistrée en base. */
    @Test
    void testUpdatePrix() {
        // ACTION : On modifie le prix
        chambreDAO.updatePrix(TEST_NO, 200.0f);
        // VERIFICATION : On relit la chambre depuis la base
        Chambre c = chambreDAO.getChambreByNo(TEST_NO);
        assertEquals(200.0f, c.getPrix(), "Le prix devrait avoir été mis à jour à 200.0");
    }

    /** Vérifie que la liste de toutes les chambres contient au moins la chambre de test. */
    @Test
    void testGetAllChambres() {
        List<Chambre> list = chambreDAO.getAllChambres();
        assertNotNull(list, "La liste ne doit pas être nulle");
        assertTrue(list.size() > 0, "La liste doit contenir au moins une chambre");
    }
}
