# Image Docker de l'application EcoleJEE (Tomcat 9 + Java 21).
#
# Construction en plusieurs étapes : le code est compilé DANS Docker avec Maven (pom.xml), il n'y a besoin
# ni d'Eclipse, ni d'un JDK, ni de Maven sur la machine.
#   docker compose up --build                          -> application + base MySQL (voir docker-compose.yml)
#   docker build --target war --output build .         -> fabrique seulement build/EcoleJEE.war

# ---------- 1. Compilation et fabrication du WAR ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# 1) le pom.xml seul : les dépendances sont téléchargées une fois et gardées en cache par Docker
#    tant que le pom.xml ne change pas (une modification du code ne les retélécharge pas)
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
# 2) le code, puis mvn package -> target/EcoleJEE.war (les tests JUnit demandent une base : non lancés ici)
COPY src ./src
COPY WebContent ./WebContent
RUN mvn -B -q package && cp target/EcoleJEE.war /app/EcoleJEE.war

# ---------- 2. Export du WAR seul (docker build --target war --output build .) ----------
FROM scratch AS war
COPY --from=build /app/EcoleJEE.war /

# ---------- 3. Image finale : Tomcat 9 + le WAR ----------
FROM tomcat:9.0-jre21-temurin
# Fuseau horaire des dates affichées (dates de prêt, dernière connexion)
ENV TZ=Europe/Paris
# Tomcat ne tourne pas en root : un utilisateur dédié, propriétaire de ses dossiers de travail
RUN groupadd --system tomcat && useradd --system --gid tomcat --home-dir /usr/local/tomcat tomcat \
 && rm -rf /usr/local/tomcat/webapps/* \
 && chown -R tomcat:tomcat /usr/local/tomcat/conf /usr/local/tomcat/webapps /usr/local/tomcat/work /usr/local/tomcat/temp /usr/local/tomcat/logs
# Le nom du fichier donne l'adresse : http://localhost:8080/EcoleJEE/
COPY --from=build --chown=tomcat:tomcat /app/EcoleJEE.war /usr/local/tomcat/webapps/EcoleJEE.war
USER tomcat
EXPOSE 8080
# Connexion à la base : variables DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD (lues par utils/DBAction)
CMD ["catalina.sh", "run"]
