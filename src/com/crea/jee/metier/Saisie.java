package com.crea.jee.metier;

/**
 * Petits outils pour lire proprement ce que l'utilisateur a tapé dans un formulaire.
 * Tous les paramètres d'une requête HTTP arrivent sous forme de texte (String) :
 * ces méthodes les nettoient ou les convertissent, et renvoient null si c'est impossible.
 */
public class Saisie {

	private Saisie() {
	}

	/**
	 * Nettoie un texte saisi.
	 *
	 * @param valeur texte brut du formulaire (peut être null)
	 * @return le texte sans espaces autour, ou null s'il est absent ou vide
	 */
	public static String texte(String valeur) {
		if (valeur == null) {
			return null;
		}
		String propre = valeur.trim();
		return propre.isEmpty() ? null : propre;
	}

	/**
	 * Convertit un texte en nombre entier.
	 *
	 * @param valeur texte saisi
	 * @return l'entier, ou null si le texte est vide ou n'est pas un entier
	 */
	public static Integer entier(String valeur) {
		String t = texte(valeur);
		if (t == null) {
			return null;
		}
		try {
			return Integer.valueOf(t);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * Convertit un texte en nombre décimal. La virgule française est acceptée (450,5 = 450.5).
	 *
	 * @param valeur texte saisi
	 * @return le nombre, ou null si le texte est vide ou n'est pas un nombre
	 */
	public static Float decimal(String valeur) {
		String t = texte(valeur);
		if (t == null) {
			return null;
		}
		// on n'accepte que des chiffres, un signe et un séparateur (pas de "NaN", "1f", "1e5"...)
		if (!t.matches("-?\\d+([.,]\\d+)?")) {
			return null;
		}
		return Float.valueOf(t.replace(',', '.'));
	}
}
