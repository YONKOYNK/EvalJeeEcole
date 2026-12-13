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
import com.crea.jee.dao.LivreDAO;
import com.crea.jee.models.Livre;
import com.crea.jee.utils.DBAction;

/**
 * Tests unitaires JUnit 5 de la classe {@link LivreDAO}.
 * Avant chaque test, on crée un élève emprunteur et un livre de test, puis on les supprime après.
 */
class LivreDAOTest {

    private static LivreDAO livreDAO;
    // Livre et élève réservés aux tests
    private final String TEST_COTE = "JUNIT_COTE";
    private final String TEST_NUM = "JUNIT_ELEVE_L"; // Emprunteur de test

    // S'exécute UNE SEULE FOIS au tout début
    @BeforeAll
    static void setUpBeforeClass() throws Exception {
        DBAction.DBConnexion();
        livreDAO = DAOFactory.getLivreDAO();
    }

    // S'exécute UNE SEULE FOIS à la toute fin
    @AfterAll
    static void tearDownAfterClass() throws Exception {
        DBAction.DBClose();
    }

    // S'exécute AVANT CHAQUE test (Création de l'élève et du livre de test)
    @BeforeEach
    void setUp() throws Exception {
        tearDown(); // Nettoyage préventif

        // 1. Création d'un faux élève emprunteur (nécessaire pour la clé étrangère)
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("INSERT INTO eleve (num, nom) VALUES (?, 'Lecteur Test')")) {
            ps.setString(1, TEST_NUM);
            ps.executeUpdate();
        }

        // 2. Création d'un livre de test (non prêté au départ, donc num = null)
        Livre l = new Livre(TEST_COTE, null, "Livre de test JUnit", null);
        livreDAO.addLivre(l);
    }

    // S'exécute APRÈS CHAQUE test (Nettoyage de la base)
    @AfterEach
    void tearDown() throws Exception {
        // 1. Suppression du livre (en premier, car il peut référencer l'élève)
        livreDAO.deleteLivre(TEST_COTE);

        // 2. Suppression de l'élève
        try (PreparedStatement ps = DBAction.getCon().prepareStatement("DELETE FROM eleve WHERE num = ?")) {
            ps.setString(1, TEST_NUM);
            ps.executeUpdate();
        }
    }

    // --- LES VRAIS TESTS ---

    /** Vérifie que le livre de test est retrouvé avec le bon titre. */
    @Test
    void testGetLivreByCote() {
        Livre l = livreDAO.getLivreByCote(TEST_COTE);
        
        assertNotNull(l, "Le livre devrait exister");
        assertEquals("Livre de test JUnit", l.getTitre(), "Le titre devrait correspondre");
    }

    /** Vérifie que la modification du titre est bien enregistrée en base. */
    @Test
    void testUpdateTitre() {
        // ACTION : On modifie le titre
        livreDAO.updateTitre(TEST_COTE, "Nouveau Titre JUnit");
        
        // VERIFICATION : On relit le livre depuis la base
        Livre l = livreDAO.getLivreByCote(TEST_COTE);
        assertEquals("Nouveau Titre JUnit", l.getTitre(), "Le titre devrait avoir été mis à jour");
    }

    /** Vérifie le prêt d'un livre à un élève et la récupération de ses livres empruntés. */
    @Test
    void testUpdateEmprunteurAndGetPretes() {
        // ACTION : On prête le livre à notre élève de test
        livreDAO.updateEmprunteur(TEST_COTE, TEST_NUM);

        // VERIFICATION 1 : Le livre a bien l'élève pour emprunteur
        Livre l = livreDAO.getLivreByCote(TEST_COTE);
        assertEquals(TEST_NUM, l.getNum(), "L'emprunteur devrait être mis à jour");

        // VERIFICATION 2 : La méthode getLivresPretes fonctionne
        List<Livre> pretes = livreDAO.getLivresPretes(TEST_NUM);
        assertNotNull(pretes, "La liste ne doit pas être nulle");
        assertTrue(pretes.size() > 0, "L'élève devrait avoir au moins un livre prêté");
    }

    /** Vérifie qu'un livre sans emprunteur apparaît dans la liste des livres disponibles. */
    @Test
    void testGetLivresDisponibles() {
        // ACTION : Récupération des livres disponibles
        List<Livre> dispos = livreDAO.getLivresDisponibles();
        
        // VERIFICATION : Le livre a été créé sans emprunteur dans le setUp(), il doit y être
        assertNotNull(dispos, "La liste ne doit pas être nulle");
        boolean trouve = false;
        for (Livre l : dispos) {
            if (l.getCote().equals(TEST_COTE)) {
                trouve = true;
                break;
            }
        }
        assertTrue(trouve, "Le livre de test devrait être dans la liste des livres disponibles");
    }

    /** Vérifie que la liste de tous les livres contient au moins le livre de test. */
    @Test
    void testGetAllLivres() {
        List<Livre> tous = livreDAO.getAllLivres();
        assertNotNull(tous, "La liste ne doit pas être nulle");
        assertTrue(tous.size() > 0, "La liste doit contenir au moins le livre de test");
    }
}
