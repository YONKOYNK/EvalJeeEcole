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
import com.crea.jee.dao.UvDAO;
import com.crea.jee.models.Uv;
import com.crea.jee.utils.DBAction;

/**
 * Tests unitaires JUnit 5 de la classe {@link UvDAO}.
 * Chaque test travaille sur une UV de test ("UV_JUNIT", 20h) créée puis supprimée automatiquement.
 */
class UvDAOTest {

    private static UvDAO uvDAO;
    // Code d'UV réservé aux tests
    private final String TEST_CODE = "UV_JUNIT";

    // S'exécute UNE SEULE FOIS au tout début
    @BeforeAll
    static void setUpBeforeClass() throws Exception {
        DBAction.DBConnexion();
        uvDAO = DAOFactory.getUvDAO();
    }

    // S'exécute UNE SEULE FOIS à la toute fin
    @AfterAll
    static void tearDownAfterClass() throws Exception {
        DBAction.DBClose();
    }

    // S'exécute AVANT CHAQUE test (Création de la donnée de test)
    @BeforeEach
    void setUp() throws Exception {
        tearDown(); // Nettoyage préventif au cas où un test précédent aurait échoué

        // Insertion d'une UV de test via SQL directement (puisqu'il n'y a pas de addUv dans le DAO)
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("INSERT INTO uv (code, nbh, coord) VALUES (?, 20, 'Prof Test')")) {
            ps.setString(1, TEST_CODE);
            ps.executeUpdate();
        }
    }

    // S'exécute APRÈS CHAQUE test (Nettoyage de la base)
    @AfterEach
    void tearDown() throws Exception {
        uvDAO.deleteUv(TEST_CODE);
    }

    // --- LES VRAIS TESTS ---

    /** Vérifie que l'UV de test est retrouvée avec le bon nombre d'heures et le bon coordinateur. */
    @Test
    void testGetUvByCode() {
        // ACTION : Récupération de l'UV
        Uv uv = uvDAO.getUvByCode(TEST_CODE);
        
        // ASSERTIONS
        assertNotNull(uv, "L'UV devrait exister");
        assertEquals(20, uv.getNbh(), "Le nombre d'heures devrait être de 20");
        assertEquals("Prof Test", uv.getCoord(), "Les coordonnées devraient correspondre");
    }

    /** Vérifie que la modification du nombre d'heures est bien enregistrée. */
    @Test
    void testUpdateNbh() {
        // ACTION : Mise à jour du nombre d'heures
        uvDAO.updateNbh(TEST_CODE, 50);
        
        // VERIFICATION
        Uv uv = uvDAO.getUvByCode(TEST_CODE);
        assertEquals(50, uv.getNbh(), "Le nombre d'heures devrait avoir été mis à jour à 50");
    }

    /** Vérifie que le changement de coordinateur est bien enregistré. */
    @Test
    void testUpdateCoord() {
        // ACTION : Mise à jour du coordinateur
        uvDAO.updateCoord(TEST_CODE, "Nouveau Prof");
        
        // VERIFICATION
        Uv uv = uvDAO.getUvByCode(TEST_CODE);
        assertEquals("Nouveau Prof", uv.getCoord(), "Le coordinateur devrait avoir été mis à jour");
    }

    /** Vérifie que la liste de toutes les UV contient au moins l'UV de test. */
    @Test
    void testGetAllUv() {
        // ACTION
        List<Uv> liste = uvDAO.getAllUv();
        
        // ASSERTIONS
        assertNotNull(liste, "La liste ne doit pas être nulle");
        assertTrue(liste.size() > 0, "La liste doit contenir au moins notre UV de test");
    }

    /** Vérifie que la recherche des UV de plus de 10h renvoie bien l'UV de test (20h). */
    @Test
    void testGetUvByNbhSup() {
        // ACTION : Chercher les UV avec plus de 10 heures
        List<Uv> liste = uvDAO.getUvByNbhSup(10);
        
        // VERIFICATION : Notre UV de test a 20h, elle doit donc être dans la liste
        assertNotNull(liste, "La liste ne doit pas être nulle");
        boolean trouve = false;
        for (Uv uv : liste) {
            if (uv.getCode().equals(TEST_CODE)) {
                trouve = true;
                break;
            }
        }
        assertTrue(trouve, "L'UV de test (20h) devrait être trouvée dans la recherche > 10h");
    }

    /** Vérifie qu'une UV supprimée n'est plus retrouvée. */
    @Test
    void testDeleteUv() {
        // ACTION : On supprime l'UV (test de la méthode delete)
        uvDAO.deleteUv(TEST_CODE);
        
        // VERIFICATION : On essaie de la récupérer, elle doit être nulle
        Uv uv = uvDAO.getUvByCode(TEST_CODE);
        assertNull(uv, "L'UV devrait être nulle suite à sa suppression");
    }
}
