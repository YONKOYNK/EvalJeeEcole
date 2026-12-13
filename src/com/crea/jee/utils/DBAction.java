package com.crea.jee.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Classe utilitaire de gestion de la connexion à la base de données MySQL "ecole3".
 * <p>
 * Version web : sous Tomcat, chaque requête HTTP s'exécute dans son propre thread.
 * La connexion est donc rangée dans un {@link ThreadLocal} : deux requêtes simultanées
 * ne partagent jamais la même connexion. Le code qui ne fait pas de web (Swing, tests JUnit)
 * continue de fonctionner tel quel, car il appelle {@link #DBConnexion()} et
 * {@link #DBClose()} depuis le même thread.
 * <p>
 * Il faut appeler {@link #DBConnexion()} avant d'utiliser un DAO, puis {@link #DBClose()}
 * quand on a fini (dans la couche métier : dans un bloc {@code finally}).
 */
public class DBAction {
	// Paramètres de connexion. Pour chacun, la première valeur trouvée est utilisée :
	//   1. propriété Java au lancement : -Ddb.host=... -Ddb.port=... -Ddb.name=... -Ddb.user=... -Ddb.password=...
	//   2. variable d'environnement    : DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD (Docker, serveur de production)
	//   3. valeur par défaut           : MySQL local, base ecole3, root / root (développement dans Eclipse)
	private static final String dbHost = parametre("db.host", "DB_HOST", "localhost");
	private static final String dbPort = parametre("db.port", "DB_PORT", "3306");
	private static final String dbName = parametre("db.name", "DB_NAME", "ecole3");
	private static final String dbPath = "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + dbName
			+ "?useUnicode=true&characterEncoding=UTF-8";
	private static final String user = parametre("db.user", "DB_USER", "root");
	private static final String password = parametre("db.password", "DB_PASSWORD", "root");

	// Une connexion, un statement et un résultat par thread
	private static final ThreadLocal<Connection> con = new ThreadLocal<>();
	private static final ThreadLocal<Statement> stm = new ThreadLocal<>();
	private static final ThreadLocal<ResultSet> res = new ThreadLocal<>();
	// Code d'erreur renvoyé par DBClose (jamais modifié : vaut toujours 0)
	private static int erreur;

	/**
	 * Lit un paramètre de connexion : propriété Java, sinon variable d'environnement, sinon valeur par défaut.
	 *
	 * @param propriete   nom de la propriété Java (-D...)
	 * @param environnement nom de la variable d'environnement
	 * @param defaut      valeur utilisée si aucune des deux n'est définie
	 * @return la valeur retenue
	 */
	private static String parametre(String propriete, String environnement, String defaut) {
		String valeur = System.getProperty(propriete);
		if (valeur == null || valeur.isEmpty()) {
			valeur = System.getenv(environnement);
		}
		return valeur == null || valeur.isEmpty() ? defaut : valeur;
	}

	/**
	 * Ouvre la connexion à la base de données pour le thread courant.
	 *
	 * @return null si la connexion a réussi, sinon l'exception rencontrée
	 */
	public static Exception DBConnexion() {
		try {
			// Chargement du driver JDBC MySQL
			Class.forName("com.mysql.cj.jdbc.Driver");
			// Ouverture de la connexion avec l'URL et les identifiants
			Connection connexion = DriverManager.getConnection(dbPath, user, password);
			con.set(connexion);
			// Création d'un Statement réutilisable
			stm.set(connexion.createStatement());
			return null;
		} catch (Exception e) {
			System.out.println("ERROR in Connexion to " + dbPath + " :" + e.getMessage());
			return e;
		}
	}

	/**
	 * Ferme le Statement puis la connexion du thread courant et les oublie.
	 * Oublier la connexion est important : Tomcat réutilise ses threads d'une requête à l'autre.
	 *
	 * @return le code d'erreur (toujours 0 dans l'implémentation actuelle)
	 */
	public static int DBClose() {
		try {
			if (stm.get() != null)
				stm.get().close();
			if (con.get() != null)
				con.get().close();
		} catch (Exception e) {
			System.out.println("ERROR in Connexion closure to " + dbPath + " : " + e.getMessage());
		} finally {
			con.remove();
			stm.remove();
			res.remove();
		}
		return erreur;
	}

	// --- Accesseurs (getters / setters) des attributs ---

	/** @return la connexion du thread courant (null si DBConnexion n'a pas été appelée) */
	public static Connection getCon() {
		return con.get();
	}

	public static void setCon(Connection c) {
		con.set(c);
	}

	public static Statement getStm() {
		return stm.get();
	}

	public static void setStm(Statement s) {
		stm.set(s);
	}

	public static ResultSet getRes() {
		return res.get();
	}

	public static void setRes(ResultSet r) {
		res.set(r);
	}
}
