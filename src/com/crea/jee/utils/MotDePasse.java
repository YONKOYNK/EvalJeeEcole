package com.crea.jee.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hachage et vérification des mots de passe avec PBKDF2 (algorithme fourni par le JDK, aucune librairie).
 * <p>
 * Une empreinte stockée a la forme {@code pbkdf2$<itérations>$<sel Base64>$<empreinte Base64>}.
 * Le sel est tiré au hasard pour chaque mot de passe : deux utilisateurs ayant le même mot de passe
 * n'ont donc pas la même empreinte, et les tables de correspondance précalculées sont inutiles.
 */
public final class MotDePasse {

	private static final String ALGORITHME = "PBKDF2WithHmacSHA256";
	private static final int ITERATIONS = 120_000;
	private static final int TAILLE_SEL = 16;      // octets
	private static final int TAILLE_EMPREINTE = 256; // bits
	private static final SecureRandom ALEA = new SecureRandom();

	private MotDePasse() {
	}

	/**
	 * Calcule l'empreinte d'un mot de passe, à enregistrer en base.
	 *
	 * @param motDePasse mot de passe en clair
	 * @return l'empreinte au format {@code pbkdf2$iterations$sel$empreinte}
	 */
	public static String hacher(String motDePasse) {
		byte[] sel = new byte[TAILLE_SEL];
		ALEA.nextBytes(sel);
		byte[] empreinte = pbkdf2(motDePasse.toCharArray(), sel, ITERATIONS, TAILLE_EMPREINTE);
		Base64.Encoder b64 = Base64.getEncoder();
		return "pbkdf2$" + ITERATIONS + "$" + b64.encodeToString(sel) + "$" + b64.encodeToString(empreinte);
	}

	/**
	 * Vérifie qu'un mot de passe saisi correspond à l'empreinte enregistrée.
	 *
	 * @param motDePasse mot de passe saisi
	 * @param stocke     empreinte lue en base
	 * @return true si le mot de passe est correct
	 */
	public static boolean verifier(String motDePasse, String stocke) {
		if (motDePasse == null || stocke == null) {
			return false;
		}
		String[] parties = stocke.split("\\$");
		if (parties.length != 4 || !"pbkdf2".equals(parties[0])) {
			return false;
		}
		try {
			int iterations = Integer.parseInt(parties[1]);
			byte[] sel = Base64.getDecoder().decode(parties[2]);
			byte[] attendu = Base64.getDecoder().decode(parties[3]);
			byte[] calcule = pbkdf2(motDePasse.toCharArray(), sel, iterations, attendu.length * 8);
			// comparaison en temps constant : ne révèle pas à quel octet les empreintes diffèrent
			return MessageDigest.isEqual(attendu, calcule);
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	private static byte[] pbkdf2(char[] motDePasse, byte[] sel, int iterations, int tailleBits) {
		try {
			PBEKeySpec spec = new PBEKeySpec(motDePasse, sel, iterations, tailleBits);
			return SecretKeyFactory.getInstance(ALGORITHME).generateSecret(spec).getEncoded();
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new IllegalStateException("PBKDF2 indisponible sur cette JVM", e);
		}
	}

	/**
	 * Petit utilitaire pour créer un compte à la main : affiche l'empreinte d'un mot de passe.
	 * Exemple : {@code java -cp build/classes com.crea.jee.utils.MotDePasse monMotDePasse}
	 *
	 * @param args le mot de passe à hacher
	 */
	public static void main(String[] args) {
		if (args.length != 1) {
			System.out.println("Usage : java com.crea.jee.utils.MotDePasse <mot de passe>");
			return;
		}
		System.out.println(hacher(args[0]));
	}
}
