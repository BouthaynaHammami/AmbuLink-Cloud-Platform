# AmbuLink Cloud Platform

API REST de démonstration pour gérer une flotte d’ambulances. Le projet est réalisé pour le sujet PFE ING-06.

## Fonctionnalités

- CRUD des ambulances : création, lecture, modification et suppression.
- Recherche par ville et filtre par statut.
- Validation des entrées et réponses d’erreur centralisées.
- Interface Swagger pour essayer les endpoints.

## Technologies et architecture

Java 21, Spring Boot 3.5, Maven, Spring Web, Spring Data JPA, MySQL 8, Bean Validation, Swagger UI, Docker Compose et JUnit 5/Mockito.

Le code est organisé en couches : `controller` reçoit les requêtes, `service` applique les règles métier, `repository` accède à MySQL. Les dossiers `entity`, `dto` et `exception` contiennent le modèle, les échanges API et la gestion des erreurs.

## Choix techniques

- **Architecture en couches et DTO** : chaque composant a une responsabilité claire. Les DTO valident les entrées et évitent d’exposer directement l’entité JPA comme contrat de l’API.
- **Pagination sur la liste générale** : elle limite la taille des réponses et permet le tri. La taille maximale est fixée à 100 pour éviter les requêtes trop volumineuses. Les filtres par ville et statut renvoient tous les résultats correspondants, conformément au périmètre actuel; une pagination pourra être ajoutée si ces résultats augmentent.
- **Une seule base MySQL partagée** : l’API se connecte au service MySQL via le réseau privé Compose. Le volume nommé conserve les données lors de la recréation des conteneurs; il ne remplace pas une sauvegarde.
- **Ordre de démarrage contrôlé** : l’API attend le health check MySQL, afin d’éviter de démarrer avant que la base soit prête. Le port MySQL n’est pas publié sur l’hôte, ce qui limite son exposition en développement.
- **Image Docker en deux étapes et utilisateur non-root** : Maven ne se trouve que dans l’étape de construction; l’image d’exécution utilise un JRE et l’application ne tourne pas avec les privilèges root.
- **Configuration hors du code** : les identifiants sont fournis par `.env`, ignoré par Git. `.env.example` documente les variables sans contenir de vrais secrets.

Docker Compose est utilisé ici pour le développement et la démonstration; il ne fournit pas à lui seul la haute disponibilité ni l’équilibrage de charge nécessaires à une production. Le plan ci-dessous décrit une évolution possible pour 500+ ambulances.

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

Compose construit l’image de l’API et attend que le health check MySQL réussisse avant de lancer l’application. Vérifiez que `mysql` est `healthy` et que `api` est `running` avec `docker compose ps`. Les deux services communiquent sur un réseau Docker privé. MySQL n’est pas publié sur un port Windows et ses données persistent dans un volume nommé.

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

Pour tester avec Postman, utilisez les URLs du tableau ci-dessus et copiez le JSON d’exemple dans le corps d’une requête `POST` ou `PUT`.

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

## Deployment plan

### Environments

- **Development:** run the API and MySQL locally with Docker Compose and fictitious data.
- **Testing:** build the same API image in CI, run automated tests, and use an isolated database with non-production credentials and test data.
- **Production:** deploy in a secured cloud network. Store secrets in a managed secrets service, use TLS for external traffic, and restrict database access to the API network.

### Scalability

For 500+ ambulances, begin with one shared MySQL database and tune indexes and resources based on observed load. Do not run a separate database for each API replica: all replicas must use the same consistent database. In production, use a managed MySQL service with high availability, automated failover, and point-in-time recovery. Keep the Spring Boot API stateless and add replicas behind a load balancer as demand grows. The general list endpoint is paginated (maximum 100 records); add pagination to city and status filters if their result sets grow. Kubernetes can be considered if operational needs justify its added complexity.

### Monitoring

Collect API availability, request latency and error rates, container CPU and memory, and database availability, connections, and storage. Centralize application and infrastructure logs, and alert on outages, sustained errors or latency, database capacity, and failed backups. The demo does not include a production monitoring stack or API health-probe endpoint; add secured readiness/liveness probes and connect them to the chosen cloud monitoring service before production.

### Backups and recovery

Use automated database backups and point-in-time recovery in production. If using `mysqldump`, schedule consistent backups (for example, nightly with `--single-transaction`), encrypt them, and store them outside the database host with access controls. Define retention and recovery objectives with the project owner. Test restoration to an isolated environment periodically. The Compose volume preserves local data but is not a backup.
