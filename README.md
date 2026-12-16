# avenirs-portfolio-statistics

Micro-service de statistiques d'utilisation de COFOLIO : il collecte les événements d'usage émis par
les autres micro-services et expose les chiffres utilisés par les indicateurs (déploiement, adoption,
engagement, usages du portfolio).

La collecte est séparée de la restitution : les événements sont conservés indépendamment de tout
tableau de bord, et leur lecture est réservée au rôle `ROLE_SUPER_ADMIN`.

| Méthode | Chemin                     | Sécurité                                                                  | Usage                                                                         |
|---------|----------------------------|---------------------------------------------------------------------------|-------------------------------------------------------------------------------|
| POST    | `/statistics/events`       | `X-API-Key` (services internes) + permission `statistic-event:record`     | Enregistre un événement (idempotent par `eventId`).                           |
| GET     | `/statistics/events/count` | `X-ADMIN-TOKEN` + permission `statistic-event:read` (`ROLE_SUPER_ADMIN`)  | Compte les événements par type, établissement (clé de metadata `institutionId`) et période. |

`X-ADMIN-TOKEN` est comparé à la propriété `admin.token` (`403` si incorrect, `503` si non configurée).
L'authentification elle-même (contexte HMAC signé, ou `X-API-Key` pour les appels de service à
service) reste requise en amont.

### Contrat d'un événement

| Champ          | Obligatoire | Description                                                                                  |
|----------------|-------------|----------------------------------------------------------------------------------------------|
| `eventId`      | non         | Identifiant choisi par l'émetteur, rend l'enregistrement idempotent.                         |
| `eventType`    | oui         | Type d'événement (`EStatisticEventType`).                                                    |
| `actorId`      | oui         | Identifiant pseudonymisé de l'acteur : HMAC-SHA256 de son eppn (64 caractères au plus). L'eppn n'est jamais reçu. |
| `actorCategory` | oui         | Catégorie de l'acteur (`STUDENT`, `STAFF`).                                                  |
| `occurredAt`   | oui         | Date de l'action.                                                                            |
| `objectType` / `objectId` | non | Cible de l'action (ex. `ACTIVITY` et son identifiant).                                |
| `metadata`     | non         | Données complémentaires (20 entrées au plus).                                                |

Le rattachement à un établissement ou à une formation est optionnel : il est porté par les clés
`institutionId` et `programId` de `metadata` (`StatisticEventMetadataKeys`), renseignées seulement
lorsque l'action s'y rattache (activité, feedback, évaluation…).

Les services émetteurs utilisent le port `StatisticEventPublisher` de `avenirs-portfolio-common`
(propriétés `avenirs.statistics.*`, voir le README de la lib).

## 🚀 Prérequis

- **Java** 25
- **Maven** 3.9.9
- **Docker**, pour la plateforme locale [srv-dev](https://github.com/avenirs-esr/srv-dev) (PostgreSQL et autres services) et les tests d'intégration (Testcontainers)

---

## 🏗️ Installation

Clone le projet :

```bash
git clone https://github.com/avenirs-esr/avenirs-portfolio-statistics.git
cd avenirs-portfolio-statistics
```

### 📦 Accès à `avenirs-portfolio-common` (GitHub Packages)

`avenirs-portfolio-common` est une dépendance Maven publiée sur GitHub Packages, qui exige un jeton
même en lecture. Une seule fois par poste :

1. Créer un jeton GitHub (classic) avec le seul droit `read:packages`.
2. Le déclarer dans `~/.m2/settings.xml`, sous l'identifiant `github` :

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>VOTRE_LOGIN_GITHUB</username>
      <password>VOTRE_JETON</password>
    </server>
  </servers>
</settings>
```

Par défaut, le build prend la dernière release de common. Pour tester une branche de common,
publiée en `<branche>-SNAPSHOT` par sa CI : `./mvnw verify -Davenirs-common.version=<branche>-SNAPSHOT`.
Pour construire l'image en local : `docker build --secret id=maven_settings,src=$HOME/.m2/settings.xml .`


---

## 🛠️ Lancer l’application

### 🐳 Dans la plateforme locale (srv-dev)

La plateforme complète (passerelle, CAS, base de données, autres services) tourne avec
[srv-dev](https://github.com/avenirs-esr/srv-dev) : voir son README pour l’installation. Le service y
tourne depuis son image `ghcr.io/avenirs-esr/avenirs-portfolio-statistics`, au tag choisi dans le `.env` de
srv-dev (`AVENIRS_PORTFOLIO_STATISTICS_IMAGE_TAG`, `develop` par défaut).

Pour tester ses modifications dans la plateforme, construire l’image avec le tag `local`, puis la
sélectionner dans srv-dev :

```bash
# dans ce dépôt
docker build --secret id=maven_settings,src=$HOME/.m2/settings.xml -t ghcr.io/avenirs-esr/avenirs-portfolio-statistics:local .
# dans srv-dev, après AVENIRS_PORTFOLIO_STATISTICS_IMAGE_TAG=local dans .env
docker compose up -d avenirs-portfolio-statistics
```

### 🚀 Mode développement

Le service peut aussi tourner hors conteneur, contre la base PostgreSQL de srv-dev (publiée sur le
port `65432`, base `avenirs_statistics`, rôle `avenirs_statistics_admin`). Le mot de passe est lu dans
la variable `DB_PASSWORD` : c’est la valeur de `SEC_AVENIRS_PORTFOLIO_STATISTICS_DB_PASSWORD` du
`.secrets.env` de srv-dev.

```bash
DB_PASSWORD=… mvn spring-boot:run
```

Le service sera accessible sur : [http://localhost:10030](http://localhost:10030). Des réglages locaux
peuvent aussi être mis dans `src/main/resources/env.properties` (ignoré par git).

---

## 📦 Base de données et changelogs Liquibase

### ✅ Appliquer les changelogs

Dans la plateforme, le service applique lui-même ses changelogs Liquibase **à son démarrage**
(`SPRING_LIQUIBASE_ENABLED=true` dans srv-dev) : un nouveau changelog s’applique en redémarrant le
service. Il n’y a plus de commande à lancer.

Pour repartir d’une base vide (supprimée, recréée, puis remplie par le service à son démarrage),
depuis le dossier `srv-dev` :

```bash
docker compose exec postgresql-primary /docker-entrypoint-initdb.d/10-avenirs-databases.sh drop statistics
docker compose exec postgresql-primary /docker-entrypoint-initdb.d/10-avenirs-databases.sh create statistics
docker compose restart avenirs-portfolio-statistics
```

---

### 🛠️ Générer un nouveau changelog

Depuis ce dépôt, avec la plateforme srv-dev démarrée (la base de référence est celle de srv-dev, la
configuration est dans `src/main/resources/liquibase.properties`) :

```bash
mvn liquibase:diff -Dliquibase.password=…   # SEC_AVENIRS_PORTFOLIO_STATISTICS_DB_PASSWORD de srv-dev
```

Un fichier sera généré dans :
`src/main/resources/db/changelog/generated/`

**⚠️ Attention** :

- Même si aucun changement n’est détecté, **un fichier vide est quand même généré** → pense à le **supprimer
  manuellement**
- Liquibase ne détecte **pas tous les changements** (nullable, renommages, contraintes, etc.)
  → Toujours **relire le changelog généré** et corriger manuellement si besoin.

---

## 🧪 Lancer les tests

```bash
 mvn clean compile javadoc:javadoc verify
```

Les tests unitaires, d’intégration et les rapports de couverture sont générés.

---

## 🧹 Code Formatting – Google Java Format (via Spotless)

This project enforces code formatting using [google-java-format](https://github.com/google/google-java-format) via
the [Spotless Maven plugin](https://github.com/diffplug/spotless).

---

### ✅ Check code formatting

Before committing or pushing code, you can verify that your Java files follow the required format:

```bash
mvn spotless:check
```

### ✨ Format code

If you find any files that are not formatted correctly, you can automatically format them using:

```bash
mvn spotless:apply
```

---

## 📚 Documentation API

L’API est documentée via **Swagger** :

👉 [http://localhost:10030/avenirs-portfolio-statistics/swagger-ui](http://localhost:10030/avenirs-portfolio-statistics/swagger-ui) (en
local)

---

## 🔍 Surveillance et santé

Le projet inclut **Spring Boot Actuator**. Pour accéder aux endpoints:

👉 [http://localhost:10030/actuator](http://localhost:10030/actuator)

---

## ⚡ CI/CD et sécurité

Le projet inclut:

✅ Lint automatique  
✅ Couverture de tests et rapports  
✅ Analyse de sécurité (Trivy)  
✅ Publication automatique des rapports sur **GitHub Pages**
