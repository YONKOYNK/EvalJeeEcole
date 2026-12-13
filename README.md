# EcoleJEE — gestion d'école (application web JEE)

Application web en architecture **MVC2** : un contrôleur unique (servlet), des classes métier, des DAO JDBC
et des vues JSP. Elle gère les tables de la base `ecole3` : **élèves, chambres, livres, UV, inscriptions**
(liste, recherche, fiche, ajout, modification, suppression), plus l'**historique des emprunts** et les comptes de connexion.
Depuis la fiche d'un élève on gère directement ses **associations** : chambre, prêts de livres, inscriptions aux UV.

| Couche | Où | Rôle |
|---|---|---|
| **Modèle** | `src/com/crea/jee/models`, `dao`, `dao/jdbc`, `utils` | Beans, interfaces DAO et leur implémentation JDBC (`PreparedStatement`), connexion (`DBAction`) |
| **Contrôleur** | `src/com/crea/jee/controleur/ControleurPrincipal.java` + `src/com/crea/jee/metier/` | La servlet lit `idaction` et appelle la classe métier correspondante |
| **Vue** | `WebContent/WEB-INF/vues/*.jsp` | Pages affichées (JSTL, aucun scriptlet) |

Le Swing d'origine (`view/MainFrame`) et les tests JUnit (`test/`) sont conservés et fonctionnent toujours.

## Démarrage rapide avec Docker (recommandé)

Il faut seulement **Docker Desktop**. Pas besoin de Java, de Tomcat, de MySQL ni d'Eclipse.

```
docker compose up --build -d
```

Puis ouvrir <http://localhost:8080/EcoleJEE/> et se connecter avec `admin` / `admin123`.

| Commande | Effet |
|---|---|
| `docker compose up --build -d` | construit l'image et démarre la base et l'application |
| `docker compose ps` | état des conteneurs (`db` doit être `healthy`) |
| `docker compose logs -f app` | journaux de Tomcat |
| `docker compose down` | arrête tout (les données sont gardées) |
| `docker compose down -v` | arrête et **efface la base** (elle est recréée au démarrage suivant) |

Ce qui se passe :
- **`db`** (image `mysql:8.4`) : au premier démarrage, MySQL crée la base `ecole3` en exécutant `data/ecole3.sql`
  (les 7 tables, les comptes de connexion et les données de démonstration). Les données sont gardées dans le volume
  `db-data`. L'application s'y connecte avec un compte dédié `ecole` (droits limités à la base `ecole3`, pas root).
  La base est aussi accessible depuis la machine sur le port **3307** (pour ne pas gêner un MySQL local sur 3306).
- **`app`** : le `Dockerfile` compile le code **dans Docker avec Maven** (étape `build`, `mvn package`), fabrique le WAR, puis le copie dans
  une image Tomcat 9 / Java 21 légère, exécutée par un utilisateur `tomcat` (pas root). L'application ne démarre
  qu'une fois MySQL prêt (`healthcheck`).
- Les mots de passe et les ports se changent dans un fichier `.env` (modèle : `.env.example`, le fichier `.env`
  n'est pas versionné).

## Maven

Le projet est un **projet Maven** (`pom.xml`, packaging `war`) : dépendances déclarées (API Servlet en `provided`,
pilote MySQL, JSTL, JUnit 5 en `test`), compilation Java 21, fabrication du WAR. Il garde l'arborescence d'Eclipse
(`src/` pour le Java, `WebContent/` pour les pages), indiquée dans le `pom.xml` : il s'ouvre aussi bien dans Eclipse
(*Import > Existing Maven Projects*, ou comme avant *Existing Projects*), IntelliJ ou VS Code.

| Commande | Effet |
|---|---|
| `mvn package` | compile et fabrique `target/EcoleJEE.war` |
| `mvn test -DskipTests=false -Ddb.name=ecole_test` | lance les 22 tests JUnit sur une base de test (ils modifient la base, d'où `skipTests` par défaut) |

Sans Maven installé, la même chose avec Docker :

```
docker run --rm -v "$PWD":/app -w /app maven:3.9-eclipse-temurin-21 mvn -B package
```

## Installation dans Eclipse (développement)

Il faut : **JDK 21**, **Tomcat 9** (`javax.servlet`), **MySQL** (3306, ou 8889 avec MAMP), et Eclipse for Enterprise Java.

1. **Base de données** : `data/ecole3.sql` crée **toute** la base en un seul fichier (MySQL 5.7 ou 8) : les 7 tables,
   les clés étrangères en cascade, les déclencheurs, les comptes `admin` / `user` et des données de démonstration
   (élèves logés, livres prêtés dont un en retard, historique, notes, une UV complète).
   `mysql -u root -p < data/ecole3.sql`, ou phpMyAdmin > *Importer*. **Il supprime et recrée les tables.**
   Base existante dont on veut **garder les données** : exécuter plutôt `data/cascade.sql`, `data/evolutions.sql`
   et `data/utilisateur.sql` (relançables sans risque).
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

## Mise en production

**Configuration** : `utils/DBAction` lit les paramètres de la base dans cet ordre : propriété Java
(`-Ddb.host=...`), puis variable d'environnement, puis valeur par défaut (MySQL local, `root`/`root`).

| Variable d'environnement | Propriété Java | Défaut |
|---|---|---|
| `DB_HOST` | `db.host` | `localhost` |
| `DB_PORT` | `db.port` | `3306` |
| `DB_NAME` | `db.name` | `ecole3` |
| `DB_USER` | `db.user` | `root` |
| `DB_PASSWORD` | `db.password` | `root` |

**Option 1 : Docker sur un serveur.** Copier le projet sur le serveur, créer un `.env` avec de vrais mots de passe,
lancer `docker compose up --build -d`. Le paramètre `restart: unless-stopped` relance tout après un redémarrage.

**Option 2 : WAR sur un Tomcat 9 existant.**
1. Fabriquer le WAR : `mvn package` → `target/EcoleJEE.war` ; sans rien installer d'autre que Docker :
   `docker build --target war --output build .` → `build/EcoleJEE.war` (Maven dans Docker).
   Avec Eclipse : clic droit sur le projet > *Export > WAR file*.
2. Créer la base sur le serveur MySQL : `mysql -u root -p < data/ecole3.sql` (tables, comptes et données).
3. Définir les variables `DB_...` pour Tomcat (par exemple dans `bin/setenv.sh` :
   `export DB_HOST=... DB_USER=... DB_PASSWORD=...`).
4. Copier `EcoleJEE.war` dans `webapps/` de Tomcat, démarrer Tomcat, ouvrir `http://serveur:8080/EcoleJEE/`.

**Avant une vraie mise en ligne** : changer les mots de passe des comptes `admin` et `user`
(menu *Administration > Gérer les comptes*) et ceux de MySQL (`.env`), et servir le site en HTTPS
(les cookies passent alors automatiquement en `Secure`).

> **Tomcat 10 ou plus récent** : ce projet utilise `javax.servlet`. Pour Tomcat 10+, il faut remplacer
> `javax.servlet` par `jakarta.servlet` dans le contrôleur et les classes métier, et utiliser JSTL 3 (`jakarta.tags.core`).

## Connexion, session et cookies

Toutes les pages demandent d'être connecté. Comptes de démonstration (créés par `data/ecole3.sql`, ou `data/utilisateur.sql` sur une base existante) :

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `admin` | `admin123` | Administrateur |
| `user` | `user123` | Utilisateur |

| Élément | Où | Rôle |
|---|---|---|
| `FiltreAuthentification` | `controleur/` | Filtre `@WebFilter("/*")` : sans session, toute page renvoie vers `/connexion` (sauf `/connexion` et `/css/`). La page demandée est gardée pour y revenir après la connexion. Les pages protégées sont envoyées avec `Cache-Control: no-store`. |
| `ConnexionControleur` | `controleur/` | `GET /connexion` affiche le formulaire, `POST /connexion` connecte, `POST /deconnexion` invalide la session. |
| `ConnexionMetier` | `metier/` | Vérifie l'identifiant et le mot de passe (service, sans session ni cookie). |
| `UtilisateurDAO`, `Utilisateur` | `dao/`, `models/` | Table `utilisateur` (login, empreinte du mot de passe, rôle `ADMIN` / `UTILISATEUR`). |
| `MotDePasse` | `utils/` | Hachage PBKDF2-SHA256 avec sel aléatoire (jamais de mot de passe en clair en base). |

**Session (`HttpSession`)** : `utilisateur` (compte connecté, sans mot de passe), `heureConnexion`,
`derniereConnexion`, `pageDemandee`. Elle expire après 30 minutes d'inactivité (`web.xml`). À chaque connexion,
l'ancienne session est invalidée et une nouvelle est créée (protection contre la fixation de session).

**Cookies** (tous `HttpOnly`, limités au chemin de l'application) :

| Cookie | Contenu | Durée | Usage |
|---|---|---|---|
| `JSESSIONID` | identifiant de session (Tomcat) | fermeture du navigateur | lien avec la session, supprimé à la déconnexion |
| `ecole_login` | identifiant | 30 jours | « Se souvenir de moi » : pré-remplit le formulaire ; effacé si la case est décochée |
| `ecole_derniere_connexion` | date de la dernière connexion | 1 an | affiche « connexion précédente le… » sur l'accueil |

Pour créer un autre compte, calculer l'empreinte de son mot de passe puis l'insérer :

```
java -cp build/classes com.crea.jee.utils.MotDePasse monMotDePasse
INSERT INTO utilisateur (login, motdepasse, role) VALUES ('nouveau', '<empreinte affichée>', 'UTILISATEUR');
```

## Espace administrateur et droits

| | Administrateur (`ADMIN`) | Utilisateur (`UTILISATEUR`) |
|---|---|---|
| Consulter élèves, chambres, livres, UV, inscriptions | oui | oui |
| Ajouter, modifier, supprimer | oui | non (boutons masqués, serveur → erreur 403) |
| Tableau de bord, gestion des comptes | oui (menu « Administration ») | non (erreur 403) |

**Une seule règle, appliquée à deux endroits** (`metier/Droits.java`) : les actions dont le nom commence par
`form`, `add`, `update`, `delete` ou `admin` sont réservées à l'administrateur.
- **Serveur** : `ControleurPrincipal` vérifie la règle avant toute action. Une action interdite renvoie une erreur
  **403**, même si l'adresse est tapée à la main ou le formulaire envoyé avec un outil.
- **Vues** : les balises `app:lien` et `app:bouton` appellent la fonction EL `droits:autorise(...)`
  (`WEB-INF/droits.tld`) et n'affichent pas les boutons interdits.
- Les actions `add…`, `update…` et `delete…` n'acceptent que **POST**.

**Tableau de bord** (`idaction=admintableaudebord`, `AdminMetier` + `StatistiquesDAO`) : nombre d'élèves
(et sans chambre), taux d'occupation des chambres, loyers, taux d'emprunt des livres, UV et inscriptions,
notes manquantes, moyenne générale, résultats par UV (inscrits, moyenne, min, max), 5 meilleurs élèves,
livres empruntés depuis plus de 30 jours. Les chiffres sont calculés en SQL (`COUNT`, `SUM`, `AVG`, `GROUP BY`).

**Gestion des comptes** (`idaction=admincomptes`) : créer un compte (mot de passe haché, 8 caractères minimum),
changer le rôle, changer le mot de passe, supprimer. L'administrateur connecté ne peut ni changer son propre rôle
ni supprimer son compte : il reste donc toujours au moins un administrateur. Un changement de rôle s'applique
à la prochaine connexion du compte concerné.

## Recherche et tri des élèves

La liste des élèves (`idaction=getallEleves`) accepte des paramètres facultatifs, tous conservés quand on change de tri :

| Paramètre | Valeurs | Effet |
|---|---|---|
| `q` | texte | recherche **partielle** dans le numéro, le nom et l'adresse (`LIKE '%…%'`), sans tenir compte des majuscules ni des accents (« eloise » trouve « Éloïse ») |
| `chambre` | `avec` / `sans` | seulement les élèves logés, ou sans chambre |
| `tri` | `num`, `nom`, `age`, `adresse`, `chambre` | colonne de tri (par défaut : `nom`) ; les valeurs vides sont toujours à la fin |
| `ordre` | `asc` / `desc` | sens du tri |

- Les **en-têtes du tableau sont cliquables** : un clic trie par la colonne (▲), un second inverse l'ordre (▼).
  Balise réutilisable `WEB-INF/tags/colonne-tri.tag` (avec `aria-sort` pour les lecteurs d'écran).
- **Sécurité** : le texte cherché passe par un `PreparedStatement`, et `%` et `_` y sont protégés (`ESCAPE`) pour
  être cherchés tels quels. Un `ORDER BY` ne peut pas recevoir de paramètre `?` : la colonne de tri est prise
  dans une **liste blanche** (`EleveDAO.COLONNES_TRI`), toute autre valeur est ignorée (pas d'injection SQL).
- « Fiche n° » ouvre directement la fiche d'un élève à partir de son numéro.

## Associations depuis la fiche de l'élève, historique des emprunts

La fiche d'un élève (`getelevebynum`) regroupe tout ce qui le concerne ; l'administrateur y fait les associations
sans passer par les autres écrans (formulaires `POST`, puis redirection vers la fiche avec un message) :

| Bloc | Action | `idaction` | Règle vérifiée (sinon message d'erreur, rien n'est modifié) |
|---|---|---|---|
| Chambre | affecter / changer / retirer | `updateChambreEleve` (`numelev`, `nochambre`, vide = retirer) | la chambre existe et a une place libre ; la place dans l'ancienne chambre est libérée |
| Livres | prêter un livre disponible | `addEmprunt` (`cotelivre`, `numelev`) | le livre existe et n'est pas déjà emprunté ; l'élève existe |
| Livres | rendre | `updateRetourLivre` (`cotelivre`) | le livre est bien emprunté |
| UV | inscrire / désinscrire, noter | `addInscription`, `deleteInscription`, `formupdatenote` | pas de double inscription |

Le paramètre `retour=eleve` ramène à la fiche de l'élève ; sans lui, à la fiche du livre ou à la liste.
La fiche d'un livre propose aussi « Prêter à » et « Enregistrer le retour ». Un utilisateur simple voit les fiches
sans ces formulaires (et le contrôleur refuse ces actions : 403).

**Historique** : la table `livre` ne garde que l'emprunt en cours ; chaque prêt et chaque retour sont enregistrés dans la
table `emprunt` (`EmpruntDAO`, date de prêt, date de retour, `NULL` = en cours). La fiche d'un livre affiche tous ses
emprunteurs successifs, la fiche d'un élève tous les livres qu'il a empruntés.

- Prêt, retour et changement d'emprunteur (aussi via *Modifier* un livre) passent tous par la même méthode
  `LivreMetier.changerEmprunteur`, dans une **transaction** : la ligne `livre` et l'historique restent cohérents.
- **Accès concurrents** : la ligne du livre, de la chambre ou de l'UV est verrouillée (`SELECT … FOR UPDATE`) avant la
  vérification. Deux administrateurs qui prêtent le même livre au même instant : le second attend, puis reçoit
  « déjà emprunté ». Une règle non respectée lève une `RegleMetierException` : `rollback` et message à l'écran.
- Élève supprimé : ses emprunts en cours sont clôturés et l'historique est conservé (« élève supprimé ») ;
  livre supprimé : son historique aussi (`ON DELETE CASCADE`).

## Chambres : capacité et occupants

Une chambre a une **capacité** (1 à 10 places) et peut accueillir plusieurs élèves : relation **1-N**, portée par la
clé étrangère `eleve.no → chambre.no` (un seul endroit, donc aucune incohérence possible entre les deux tables).

- La liste, la fiche et le tableau de bord affichent **occupants / places** (« complète », « libre », « n place(s) »)
  et le taux d'occupation des places. La fiche d'une chambre liste ses occupants ; l'administrateur peut y
  **affecter** un élève sans chambre ou **retirer** un occupant. La fiche de l'élève montre ses colocataires et
  propose seulement les chambres qui ont une place libre.
- **Pas de dépassement de capacité, pas de double affectation** : un élève n'a qu'une colonne `no` (une seule chambre) ;
  l'affectation verrouille la chambre (`SELECT … FOR UPDATE`) et recompte ses occupants avant d'accepter
  (`EleveMetier.processUpdateChambre`). Testé avec 8 affectations simultanées sur une chambre double : 2 acceptées.
- La capacité ne peut pas descendre sous le nombre d'occupants. Supprimer une chambre laisse ses occupants sans chambre.
- Base existante (ancien modèle « un occupant » dans `chambre.num`) : `data/evolutions.sql` recopie l'occupant
  dans `eleve.no`, puis supprime la colonne.

## UV : intitulé, crédits et capacité

Une UV a, en plus de son code, de ses heures et de son coordinateur : un **intitulé**, un nombre de **crédits ECTS**
(0 à 60) et une **capacité** (nombre de places ; vide = pas de limite). Ces champs sont facultatifs : le Swing et les
anciennes données continuent de fonctionner. Base existante : `data/evolutions.sql` ajoute les colonnes.

- La liste, la fiche de l'UV et le tableau de bord affichent **inscrits / places** et le taux de remplissage, avec une
  étiquette « complète ». Dans les menus d'inscription, une UV complète est grisée.
- **Inscription refusée quand l'UV est complète**, même si deux administrateurs inscrivent en même temps : l'UV est
  verrouillée (`SELECT … FOR UPDATE`), puis les inscrits sont recomptés (`LOCK IN SHARE MODE`) avant l'ajout, dans la même
  transaction (`InscritMetier.inscrire`). Testé avec 10 inscriptions simultanées sur une UV de 3 places : 3 acceptées.
- La capacité d'une UV ne peut pas être réduite sous le nombre d'élèves déjà inscrits.

## Mises à jour en cascade, transactions et intégrité

Le projet utilise JDBC (pas JPA) : l'équivalent des `CascadeType` de JPA est configuré **dans la base**,
sur les clés étrangères. La cohérence est garantie à trois niveaux.

**1. Base de données : clés étrangères** (`data/ecole3.sql` ; base déjà existante : `data/cascade.sql`)

| Clé étrangère | Vers | ON UPDATE | ON DELETE | Effet |
|---|---|---|---|---|
| `inscrit.num` | `eleve.num` | CASCADE | CASCADE | élève supprimé → ses inscriptions aussi |
| `inscrit.code` | `uv.code` | CASCADE | CASCADE | UV supprimée → ses inscriptions aussi |
| `livre.num` | `eleve.num` | CASCADE | SET NULL | élève supprimé → livre rendu |
| `eleve.no` | `chambre.no` | CASCADE | SET NULL | chambre supprimée → ses occupants n'ont plus de chambre |
| `emprunt.cote` | `livre.cote` | CASCADE | CASCADE | livre supprimé → son historique aussi |
| `emprunt.num` | `eleve.num` | CASCADE | SET NULL | élève supprimé → l'historique est gardé, sans élève |

Une inscription n'existe pas sans élève ni sans UV (`CASCADE`, équivalent de `orphanRemoval`) ; un livre existe
sans élève et un élève sans chambre (`SET NULL`). Supprimer un élève libère sa place dans sa chambre (c'est l'élève
qui porte le numéro de sa chambre). `ON UPDATE CASCADE` : **changer le numéro d'un élève** (formulaire
*Modifier* ; le champ Numéro est modifiable) met à jour ses livres, ses inscriptions et son historique d'emprunts.
Le déclencheur `eleve_avant_suppression` remet aussi à `NULL` la date de prêt des livres rendus, et
`eleve_avant_suppression_emprunts` clôture ses emprunts en cours dans l'historique (même si l'élève est supprimé
directement en SQL, sans passer par l'application).

**2. Application : transactions** (`Metier.enTransaction`). Les opérations en plusieurs requêtes
(supprimer un élève ou une UV, ajouter/modifier/supprimer une chambre, changer de numéro, modifier un livre,
prêter/rendre un livre, attribuer une chambre, inscrire un élève)
sont exécutées en **une seule transaction** : `setAutoCommit(false)`, puis `commit()` si tout réussit,
`rollback()` sinon. La base ne reste jamais « à moitié modifiée ».

**3. Erreurs** : les DAO ne se contentent plus d'afficher l'erreur SQL dans la console, ils lèvent une
`DAOException`. Elle provoque le `rollback`, puis le contrôleur affiche « l'opération a été annulée » (HTTP 500)
et écrit le détail dans le journal du serveur. Les erreurs 404 et 500 ont une page dédiée (`web.xml`).

**Démonstration** (la base n'est pas modifiée, tout se termine par un `ROLLBACK`) :

```
mysql -u root -p --table ecole3 < data/demo-cascade.sql
docker compose exec -T db sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" --table ecole3' < data/demo-cascade.sql
```

Le script crée une chambre double avec deux élèves, dont un avec un livre emprunté et deux inscriptions,
change son numéro (tout suit), le supprime (place libérée, livre rendu, historique clôturé, inscriptions supprimées),
supprime la chambre (son autre occupant n'a plus de chambre), supprime une UV (ses inscriptions disparaissent),
puis annule tout. Dans phpMyAdmin : onglet *SQL*, coller le contenu du fichier.

## Fonctionnement : le paramètre `idaction`

Chaque lien ou formulaire envoie `idaction` au contrôleur, qui choisit la classe métier et la page à afficher :

```
navigateur ──idaction=getallEleves──▶ ControleurPrincipal ──▶ EleveMetier.processGetAll()
                                                                  │  (utilise EleveDAO, ChambreDAO...)
navigateur ◀── eleves.jsp (vue) ◀── forward ◀─────────────────────┘
```

| Rubrique | Actions (`idaction`) |
|---|---|
| Élèves | `getallEleves` (+ `q`, `chambre`, `tri`, `ordre`), `getelevebynum`, `getelevesbynom`, `formaddeleve`, `addEleve`, `formupdateeleve`, `updateEleve`, `deleteEleve`, `updateChambreEleve` |
| Chambres | `getallChambres`, `getchambreslibres`, `getchambrebyno`, `formaddchambre`, `addChambre`, `formupdatechambre`, `updateChambre`, `deleteChambre` |
| Livres | `getallLivres`, `getlivresdispo`, `getlivresbyeleve`, `getlivrebycote`, `formaddlivre`, `addLivre`, `formupdatelivre`, `updateLivre`, `deleteLivre`, `addEmprunt`, `updateRetourLivre` |
| UV | `getallUvs`, `getuvbycode`, `getuvsbynbh`, `formadduv`, `addUv`, `formupdateuv`, `updateUv`, `deleteUv` |
| Inscriptions | `getallInscriptions`, `getinscriptionsbyeleve`, `getinscriptionsbyuv`, `formaddinscription`, `addInscription`, `formupdatenote`, `updateNote`, `deleteInscription` |
| Administration | `admintableaudebord`, `admincomptes`, `addCompte`, `updateRoleCompte`, `updateMotDePasseCompte`, `deleteCompte` |

**Cycle d'une requête** (forward ou redirect) :

```
Consultation (GET)            navigateur ─GET─▶ contrôleur ─▶ métier ─▶ DAO ─▶ forward vers la JSP ─▶ page
Modification réussie (POST)   navigateur ─POST─▶ contrôleur ─▶ métier (transaction) ─▶ 303 See Other
                              navigateur ─GET─▶ contrôleur ─▶ fiche ou liste, avec le message « flash »
Erreur de saisie (POST)       navigateur ─POST─▶ contrôleur ─▶ métier ─▶ forward vers le formulaire pré-rempli + erreur
```

- **Post / Redirect / Get** : après un ajout, une modification ou une suppression réussis, la méthode métier renvoie
  `rediriger("getelevebynum", "numelev", num)` au lieu d'une JSP. Le contrôleur répond **303 See Other** : le
  navigateur affiche la fiche ou la liste avec une requête GET. Actualiser la page (F5) ou revenir en arrière
  ne renvoie donc jamais le formulaire une deuxième fois (pas de double ajout ni de double suppression).
- Le message de succès passe d'une requête à l'autre par la **session** (« message flash ») et n'est affiché qu'une fois.
- **Forward** seulement pour les consultations et pour réafficher un formulaire en erreur (les valeurs saisies sont conservées).

Règles importantes :
- Les actions `add...`, `update...` et `delete...` n'acceptent que **POST** (jamais un simple lien).
- Les actions `form...`, `add...`, `update...`, `delete...` et `admin...` sont réservées à l'administrateur (voir plus haut).
- Les pages JSP sont dans `WEB-INF/vues` : on ne peut pas les ouvrir directement, seulement via le contrôleur.
- Chaque requête ouvre sa propre connexion MySQL (`DBAction` utilise un `ThreadLocal`) et la ferme dans un `finally`.
- Toutes les valeurs affichées passent par `<c:out>` (protection contre le XSS) ; toutes les requêtes SQL sont des `PreparedStatement`.
- **Interface adaptée à tous les écrans** (`css/style.css`, sans bibliothèque) : sur téléphone, menu replié derrière un
  bouton ☰ (case à cocher + CSS, sans JavaScript), tableaux qui défilent horizontalement, formulaires pleine largeur,
  boutons d'au moins 44 px pour le doigt ; mise en page d'impression (sans menus ni boutons) ; contour visible au
  clavier (`:focus-visible`). Notes au format français (« 14,5 / 20 », balise `note.tag`).
- Validation côté serveur : champs obligatoires, doublons, longueurs, âge 1 à 120, prix > 0, note entre 0 et 20 (virgule acceptée).
- Supprimer un élève libère sa place en chambre, rend ses livres et supprime ses inscriptions ; supprimer une UV supprime ses inscriptions
  (dans une transaction, et garanti aussi par la base : voir « Mises à jour en cascade »).

## Accès aux données : interfaces DAO et fabrique

Chaque table a une **interface** DAO dans `com.crea.jee.dao` (`EleveDAO`, `ChambreDAO`, `LivreDAO`, `EmpruntDAO`, `UvDAO`,
`InscritDAO`, `UtilisateurDAO`, `StatistiquesDAO`) : c'est le contrat (méthodes documentées, constantes comme
`EleveDAO.COLONNES_TRI`). L'implémentation JDBC est dans `com.crea.jee.dao.jdbc` (`EleveDAOJdbc`…, méthodes `@Override`).

```java
EleveDAO dao = DAOFactory.getEleveDAO();   // jamais « new EleveDAOJdbc() » en dehors de DAOFactory
```

La couche métier, le Swing et les tests ne connaissent que les interfaces. `DAOFactory` est le seul endroit qui choisit
l'implémentation : passer à JPA, ou à des DAO factices pour tester le métier sans base, ne demande de modifier que cette
classe (principe d'inversion des dépendances). Toute erreur SQL devient une `DAOException` (voir *Transactions* plus haut).

**Tests JUnit 5** (`src/com/crea/jee/test`, 22 tests sur les DAO) : `mvn test -DskipTests=false` (voir *Maven*), ou dans
Eclipse, clic droit sur le dossier `test` > *Run As > JUnit Test*. Ils modifient la base : les lancer sur une base de test, par exemple avec `-Ddb.name=ecole_test`
(créée avec `data/ecole3.sql` en remplaçant `ecole3` par `ecole_test`).

## Ajouter une fonctionnalité (exemple)

1. Ajouter la méthode dans l'interface DAO (`dao/`) et son SQL dans l'implémentation (`dao/jdbc/`).
2. Ajouter une méthode `process...` dans la classe métier (`metier/`) qui remplit la requête (`request.setAttribute`) et renvoie la page.
3. Ajouter une ligne `entry("...", MaClasseMetier::processXxx)` dans la table `ACTIONS` de `ControleurPrincipal`.
4. Créer ou compléter la JSP dans `WEB-INF/vues` et ajouter un lien `<app:lien idaction="..." libelle="..."/>`.

## Balises maison (`WEB-INF/tags`)
- `<app:lien idaction="getallEleves" libelle="Élèves"/>` : lien vers une action (paramètres facultatifs `n1`/`v1`, `n2`/`v2`).
- `<app:bouton idaction="deleteEleve" libelle="Supprimer" n1="numelev" v1="${e.num}" confirmation="..."/>` : bouton POST avec confirmation.
