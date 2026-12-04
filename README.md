# AmbuLink Cloud Platform

API REST de démonstration pour gérer une flotte d’ambulances. Le projet est réalisé pour le sujet PFE ING-06.

## Fonctionnalités

- CRUD des ambulances : création, lecture, modification et suppression.
- Recherche par ville et filtre par statut.
- Pagination et tri sur la liste générale.
- Validation des entrées et réponses d’erreur centralisées.
- Interface Swagger pour essayer les endpoints.

## Technologies et architecture

Java 21, Spring Boot 3.5, Maven, Spring Web, Spring Data JPA, MySQL 8, Bean Validation, Swagger UI, Docker Compose et JUnit 5/Mockito.

Le code est organisé en couches : `controller` reçoit les requêtes, `service` applique les règles métier, `repository` accède à MySQL. Les dossiers `entity`, `dto` et `exception` contiennent le modèle, les échanges API et la gestion des erreurs.

## Démarrage avec Docker

Prérequis : Docker Desktop avec le moteur Linux et Docker Compose.

À la racine du projet, créez le fichier local de configuration s’il n’existe pas :

```powershell
if (!(Test-Path .env)) { Copy-Item .env.example .env }
notepad .env
```

Dans `.env`, choisissez deux mots de passe locaux distincts. Ne partagez pas ce fichier et ne le publiez pas sur GitHub; `.gitignore` l’exclut du dépôt.

Démarrez l’API et MySQL :

```powershell
docker compose config --quiet
docker compose up --build -d
docker compose ps
```

Compose construit l’image de l’API et attend que le health check MySQL réussisse avant de lancer l’application. Les deux services communiquent sur un réseau Docker privé. MySQL n’est pas publié sur un port Windows et ses données persistent dans un volume nommé.

| Adresse | Utilisation |
| --- | --- |
| `http://localhost:8081/swagger-ui/index.html` | Essayer l’API avec Swagger |
| `http://localhost:8081/v3/api-docs` | Spécification OpenAPI |

Le port `8081` côté Windows est redirigé vers le port `8080` de l’API dans son conteneur.

### Variables d’environnement

| Variable | Rôle | Valeur par défaut |
| --- | --- | --- |
| `DB_NAME` | Nom de la base MySQL | `ambulink_db` |
| `DB_USERNAME` | Utilisateur de l’application | `ambulink` |
| `DB_PASSWORD` | Mot de passe de cet utilisateur | À définir dans `.env` |
| `DB_ROOT_PASSWORD` | Mot de passe administrateur MySQL | À définir dans `.env` |

## Endpoints

Les statuts possibles sont `AVAILABLE`, `IN_MISSION` et `MAINTENANCE`.

| Méthode | Endpoint | Résultat |
| --- | --- | --- |
| `POST` | `/api/ambulances` | Créer une ambulance |
| `GET` | `/api/ambulances?page=0&size=20&sort=code,asc` | Liste générale paginée et triée |
| `GET` | `/api/ambulances/{id}` | Lire une ambulance |
| `PUT` | `/api/ambulances/{id}` | Modifier une ambulance |
| `DELETE` | `/api/ambulances/{id}` | Supprimer une ambulance |
| `GET` | `/api/ambulances/city/{city}` | Rechercher par ville, sans distinction de casse |
| `GET` | `/api/ambulances/status/{status}` | Filtrer par statut |

Les recherches par ville et statut ne prennent pas de paramètres de pagination et renvoient un tableau JSON de tous les résultats correspondants. La taille des pages de la liste générale est limitée à 100.

Exemple de corps pour `POST /api/ambulances` :

```json
{
  "code": "AMB-101",
  "city": "Lyon",
  "status": "AVAILABLE",
  "latitude": 45.764,
  "longitude": 4.8357
}
```

Les champs `code`, `city` et `status` sont obligatoires. Les coordonnées sont facultatives, mais doivent respecter les limites géographiques. Réponses courantes : `201` pour une création, `200` pour une lecture/modification, `204` pour une suppression, `400` pour une requête invalide, `404` pour un ID absent et `409` pour un code déjà utilisé.

La collection de requêtes fictives pour Postman se trouve dans `postman/AmbuLink API.postman_collection.json`.

## Tests

Avec un JDK 21 et Maven :

```powershell
mvn clean verify
```

## Journaux et arrêt

```powershell
docker compose logs -f api
docker compose logs -f mysql
docker compose stop
docker compose start
```

Pour arrêter et supprimer les conteneurs tout en conservant les données :

```powershell
docker compose down
```

`docker compose down -v` supprime aussi le volume MySQL et toutes les données qu’il contient.

## Déploiement

Compose sert au développement et à la démonstration. Le [plan de déploiement](deployment-plan.md) décrit les environnements, la mise à l’échelle, la supervision, les sauvegardes et la sécurité en production.
