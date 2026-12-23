# =====================================================================
# Construction en TROIS ETAPES (multi-stage build).
#
# Preparation : fixer la version du pom, pour garder les dependances en cache.
# Etape 1 : compiler avec Maven et le JDK complet.
# Etape 2 : ne garder que le .jar et une JRE.
#
# Interet : l'image finale ne contient ni Maven, ni le JDK, ni le code
# source. Elle pese quelques dizaines de megaoctets au lieu de
# plusieurs centaines, et sa surface d'attaque est reduite d'autant.
# =====================================================================

# ---------- Preparation : pom a version fixe ----------
# release-please change la <version> du projet a chaque release. Sans cette
# etape, Docker croit que les dependances ont change et retelecharge tout
# depuis Maven Central, qui repond parfois 429 (trop de requetes).
FROM maven:3.9-eclipse-temurin-21 AS pom
WORKDIR /pom
COPY pom.xml .
# grep arrete la construction si sed n'a rien remplace : sinon le cache
# cesserait de servir sans aucun message.
RUN sed -i '/<artifactId>recommendation-service<\/artifactId>/{n;s|<version>.*</version>|<version>0.0.0</version>|}' pom.xml \
    && grep -q '<version>0.0.0</version>' pom.xml

# ---------- Etape 1 : compilation ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Filet pour les rares vrais telechargements : 6 tentatives au lieu de 3.
# Le MAVEN_ARGS des workflows (#195) n'entre pas dans docker build.
ENV MAVEN_ARGS=-Daether.connector.http.retryHandler.count=6

# On telecharge les dependances avec le pom a version fixe (etape pom).
# Docker garde cette couche en cache : elle n'est refaite que si le pom
# change ailleurs que dans sa version, ou si l'image Maven change.
COPY --from=pom /pom/pom.xml .
RUN mvn -B dependency:go-offline

# Le vrai pom.xml arrive APRES le telechargement : il remplace la copie a
# version fixe, et le .jar porte ainsi la vraie version du service.
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Etape 2 : execution ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Utilisateur NON PRIVILEGIE. Par defaut un conteneur tourne en root ;
# une faille dans l'application donnerait alors les pleins pouvoirs
# dans le conteneur.
RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=build /build/target/*.jar app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
