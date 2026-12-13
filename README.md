# EcoleJEE — gestion d'école (application web JEE)

Application web en architecture **MVC2** : un contrôleur unique (servlet), des classes métier, des DAO JDBC
et des vues JSP. Elle gère les 5 tables de la base `ecole3` : **élèves, chambres, livres, UV, inscriptions**
(liste, recherche, fiche, ajout, modification, suppression).

| Couche | Où | Rôle |
|---|---|---|
| **Modèle** | `src/com/crea/jee/models`, `dao`, `utils` | Beans, requêtes SQL (`PreparedStatement`), connexion (`DBAction`) |
| **Contrôleur** | `src/com/crea/jee/controleur/ControleurPrincipal.java` + `src/com/crea/jee/metier/` | La servlet lit `idaction` et appelle la classe métier correspondante |
| **Vue** | `WebContent/WEB-INF/vues/*.jsp` | Pages affichées (JSTL, aucun scriptlet) |

Le Swing d'origine (`view/MainFrame`) et les tests JUnit (`test/`) sont conservés et fonctionnent toujours.

## Installation

Il faut : **JDK 21**, **Tomcat 9** (`javax.servlet`), **MySQL** (3306, ou 8889 avec MAMP), et Eclipse for Enterprise Java.

1. **Base de données** : le schéma de `data/ecole3.sql` est l'export phpMyAdmin de la base `ecole3` (MySQL 8, avec clés étrangères
   entre `chambre`, `eleve`, `livre` et `inscrit`). Si tu as déjà cette base avec tes données (par exemple dans MAMP), **ne l'exécute pas** :
   il supprime et recrée les 5 tables. Sinon : phpMyAdmin > Importer, ou `mysql -u root -p < data/ecole3.sql`.
2. **Connexion** : `src/com/crea/jee/utils/DBAction.java` utilise par défaut `localhost:3306`, base `ecole3`, utilisateur `root`,
   mot de passe `root`. Avec MAMP, MySQL est sur le port **8889** : lancer Tomcat avec `-Ddb.port=8889`
   (en terminal : `export JAVA_OPTS="-Ddb.port=8889"` avant `catalina run` ; dans Eclipse : double-clic sur le serveur Tomcat >
   *Open launch configuration* > onglet *Arguments* > *VM arguments*). Autres réglages possibles :
   `-Ddb.host=... -Ddb.name=... -Ddb.user=... -Ddb.password=...`.
3. **Eclipse** : *File > Import > General > Existing Projects into Workspace*, choisir le dossier `EcoleJEE`.
   Si Eclipse ne propose pas « Apache Tomcat v9.0 » comme runtime : clic droit sur le projet > *Properties >
   Targeted Runtimes*, cocher Tomcat 9 (à créer au besoin via *Window > Preferences > Server > Runtime Environments*).
4. **Lancer** : clic droit sur le projet > *Run As > Run on Server* (Tomcat 9), puis ouvrir
   <http://localhost:8080/EcoleJEE/>.

Sans Eclipse : copier `EcoleJEE.war` dans le dossier `webapps` de Tomcat 9, démarrer Tomcat, ouvrir
<http://localhost:8080/EcoleJEE/>.

> **Tomcat 10 ou plus récent** : ce projet utilise `javax.servlet`. Pour Tomcat 10+, il faut remplacer
> `javax.servlet` par `jakarta.servlet` dans le contrôleur et les classes métier, et utiliser JSTL 3 (`jakarta.tags.core`).

## Fonctionnement : le paramètre `idaction`

Chaque lien ou formulaire envoie `idaction` au contrôleur, qui choisit la classe métier et la page à afficher :

```
navigateur ──idaction=getallEleves──▶ ControleurPrincipal ──▶ EleveMetier.processGetAll()
                                                                  │  (utilise EleveDAO, ChambreDAO...)
navigateur ◀── eleves.jsp (vue) ◀── forward ◀─────────────────────┘
```

| Rubrique | Actions (`idaction`) |
|---|---|
| Élèves | `getallEleves`, `getelevebynum`, `getelevesbynom`, `formaddeleve`, `addEleve`, `formupdateeleve`, `updateEleve`, `deleteEleve` |
| Chambres | `getallChambres`, `getchambreslibres`, `getchambrebyno`, `formaddchambre`, `addChambre`, `formupdatechambre`, `updateChambre`, `deleteChambre` |
| Livres | `getallLivres`, `getlivresdispo`, `getlivresbyeleve`, `getlivrebycote`, `formaddlivre`, `addLivre`, `formupdatelivre`, `updateLivre`, `deleteLivre` |
| UV | `getallUvs`, `getuvbycode`, `getuvsbynbh`, `formadduv`, `addUv`, `formupdateuv`, `updateUv`, `deleteUv` |
| Inscriptions | `getallInscriptions`, `getinscriptionsbyeleve`, `getinscriptionsbyuv`, `formaddinscription`, `addInscription`, `formupdatenote`, `updateNote`, `deleteInscription` |

Règles importantes :
- Les actions `delete...` n'acceptent que **POST** (jamais un simple lien).
- Les pages JSP sont dans `WEB-INF/vues` : on ne peut pas les ouvrir directement, seulement via le contrôleur.
- Chaque requête ouvre sa propre connexion MySQL (`DBAction` utilise un `ThreadLocal`) et la ferme dans un `finally`.
- Toutes les valeurs affichées passent par `<c:out>` (protection contre le XSS) ; toutes les requêtes SQL sont des `PreparedStatement`.
- Validation côté serveur : champs obligatoires, doublons, longueurs, âge 1 à 120, prix > 0, note entre 0 et 20 (virgule acceptée).
- Supprimer un élève libère sa chambre, rend ses livres et supprime ses inscriptions ; supprimer une UV supprime ses inscriptions.

## Ajouter une fonctionnalité (exemple)

1. Ajouter la méthode SQL dans le DAO concerné (`dao/`).
2. Ajouter une méthode `process...` dans la classe métier (`metier/`) qui remplit la requête (`request.setAttribute`) et renvoie la page.
3. Ajouter un `else if (idaction.equals("..."))` dans `ControleurPrincipal`.
4. Créer ou compléter la JSP dans `WEB-INF/vues` et ajouter un lien `<app:lien idaction="..." libelle="..."/>`.

## Balises maison (`WEB-INF/tags`)
- `<app:lien idaction="getallEleves" libelle="Élèves"/>` : lien vers une action (paramètres facultatifs `n1`/`v1`, `n2`/`v2`).
- `<app:bouton idaction="deleteEleve" libelle="Supprimer" n1="numelev" v1="${e.num}" confirmation="..."/>` : bouton POST avec confirmation.
