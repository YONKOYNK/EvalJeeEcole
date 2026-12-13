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
import com.crea.jee.dao.EleveDAO;
import com.crea.jee.models.Chambre;
import com.crea.jee.models.Eleve;
import com.crea.jee.utils.DBAction;

/**
 * Tests unitaires JUnit 5 de la classe {@link ChambreDAO}.
 * Chaque test travaille sur une chambre de test (n° 9999) créée puis supprimée automatiquement.
 */
class ChambreDAOTest {

    private static ChambreDAO chambreDAO;
    private static EleveDAO eleveDAO;
    // Élèves de test affectés à la chambre de test
    private static final String[] TEST_ELEVES = { "TESTCH1", "TESTCH2" };
    // Numéro de chambre réservé aux tests (choisi pour ne pas entrer en conflit avec les vraies données)
    private final int TEST_NO = 9999; 

    // S'exécute UNE SEULE FOIS au tout début
    @BeforeAll
    static void setUpBeforeClass() throws Exception {
        DBAction.DBConnexion(); 
        chambreDAO = DAOFactory.getChambreDAO();
        eleveDAO = DAOFactory.getEleveDAO();
    }

    // S'exécute UNE SEULE FOIS à la toute fin
    @AfterAll
    static void tearDownAfterClass() throws Exception {
        DBAction.DBClose(); 
    }

    // S'exécute AVANT CHAQUE test
    @BeforeEach
    void setUp() throws Exception {
        // Nettoyage préventif et insertion de la chambre de test (chambre double)
        nettoyer();
        chambreDAO.addChambre(new Chambre(TEST_NO, 150.0f, 2));
    }

    // S'exécute APRÈS CHAQUE test
    @AfterEach
    void tearDown() throws Exception {
        // Nettoyage après le test
        nettoyer();
    }

    private void nettoyer() {
        for (String num : TEST_ELEVES) eleveDAO.deleteEleve(num);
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

    /** Vérifie la capacité et le comptage des occupants : la chambre double est complète avec 2 élèves. */
    @Test
    void testCapaciteEtOccupants() {
        Chambre vide = chambreDAO.getChambreByNo(TEST_NO);
        assertEquals(2, vide.getCapacite(), "La chambre de test est une chambre double");
        assertTrue(vide.isLibre(), "La chambre neuve n'a aucun occupant");

        for (String num : TEST_ELEVES) eleveDAO.addEleve(new Eleve(num, TEST_NO, "Élève " + num, 20, null));

        Chambre pleine = chambreDAO.getChambreByNo(TEST_NO);
        assertEquals(2, pleine.getNbOccupants(), "Les deux élèves de test occupent la chambre");
        assertTrue(pleine.isComplete(), "La chambre doit être complète");
        assertEquals(0, pleine.getPlacesLibres());
        assertEquals(TEST_NO, chambreDAO.getChambreByOccupant(TEST_ELEVES[0]).getNo());
        assertTrue(chambreDAO.getChambresAvecPlaceLibre().stream().noneMatch(c -> c.getNo() == TEST_NO),
                "Une chambre complète n'apparaît pas parmi les chambres avec places libres");
    }

    /** Vérifie que supprimer la chambre laisse ses occupants sans chambre (ON DELETE SET NULL). */
    @Test
    void testSuppressionLibereLesOccupants() {
        eleveDAO.addEleve(new Eleve(TEST_ELEVES[0], TEST_NO, "Élève test", 20, null));
        chambreDAO.deleteChambre(TEST_NO);
        assertNull(chambreDAO.getChambreByNo(TEST_NO));
        assertNull(eleveDAO.getEleveByNum(TEST_ELEVES[0]).getNo(), "L'élève ne doit plus avoir de chambre");
    }
}
