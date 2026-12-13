<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Gestion de l'école</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
	<a class="logo" href="${pageContext.request.contextPath}/index.jsp">Gestion de l'école</a>
	<%-- le menu n'apparaît qu'une fois connecté (l'utilisateur est rangé en session par ConnexionControleur) --%>
	<c:if test="${not empty sessionScope.utilisateur}">
	<%-- petit écran : le menu est replié derrière le bouton ☰ (case à cocher + CSS, sans JavaScript) --%>
	<input type="checkbox" id="menu-bascule" class="menu-bascule" aria-hidden="true" />
	<label for="menu-bascule" class="burger" aria-label="Ouvrir ou fermer le menu">☰ Menu</label>
	<nav aria-label="Menu principal">
		<app:lien idaction="getallEleves" libelle="Élèves" classe="menu" />
		<app:lien idaction="getallChambres" libelle="Chambres" classe="menu" />
		<app:lien idaction="getallLivres" libelle="Livres" classe="menu" />
		<app:lien idaction="getallUvs" libelle="UV" classe="menu" />
		<app:lien idaction="getallInscriptions" libelle="Inscriptions" classe="menu" />
		<%-- affiché seulement pour l'administrateur (la balise app:lien applique la règle de metier.Droits) --%>
		<app:lien idaction="admintableaudebord" libelle="Administration" classe="menu menu-admin" />
	</nav>
	<div class="compte">
		<span><c:out value="${sessionScope.utilisateur.login}" />
			<span class="etiquette role"><c:out value="${sessionScope.utilisateur.libelleRole}" /></span></span>
		<form method="post" action="${pageContext.request.contextPath}/deconnexion" class="enligne">
			<button type="submit" class="bouton bouton-clair">Se déconnecter</button>
		</form>
	</div>
	</c:if>
</header>
<main>
<%-- messages placés par la couche métier : "message" (succès) et "erreur" --%>
<c:if test="${not empty message}"><p class="alerte succes"><c:out value="${message}" /></p></c:if>
<c:if test="${not empty erreur}"><p class="alerte erreur"><c:out value="${erreur}" /></p></c:if>
