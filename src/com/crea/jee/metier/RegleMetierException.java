package com.crea.jee.metier;

/**
 * Règle métier non respectée, détectée <b>pendant</b> une transaction (livre déjà emprunté, UV complète,
 * chambre déjà occupée…).
 * <p>
 * La lever dans {@link Metier#enTransaction} annule la transaction ({@code rollback}) ; la méthode métier
 * l'attrape ensuite pour afficher son message à l'utilisateur.
 */
public class RegleMetierException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	/** @param message explication affichée à l'utilisateur */
	public RegleMetierException(String message) {
		super(message);
	}
}
