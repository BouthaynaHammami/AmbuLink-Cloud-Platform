# ING-06 — AmbuLink

API REST de démonstration pour gérer une flotte d’ambulances. Ce projet utilise Java 21, Spring Boot et MySQL. Les données utilisées doivent être fictives.

## Lancer le projet

Prérequis : Docker et Docker Compose.

1. Copiez `.env.example` vers `.env` et remplacez les mots de passe d’exemple.
2. À la racine du projet, exécutez :

```bash
docker compose up --build
```

L’API est disponible à `http://localhost:8081` et sa documentation à `http://localhost:8081/swagger-ui/index.html`. Pour arrêter les services : `docker compose down`.

Le fichier `docker-compose.yml` démarre l’API et MySQL. Il attend que la base soit prête avant de lancer l’API et conserve les données MySQL dans un volume Docker. Cette configuration sert au test et au développement ; elle ne constitue pas à elle seule une configuration de production.

## Plan de déploiement

### Environnements

- **Développement** : lancement local avec Docker Compose et données fictives.
- **Test / préproduction** : déploiement isolé de la production, avec une base distincte et des données fictives. Les changements sont vérifiés avant leur promotion.
- **Production** : images Docker versionnées et publiées dans un registre, déployées sur une plateforme cloud avec secrets gérés hors du dépôt. La base et le réseau de production sont séparés des autres environnements.

### Mise à l’échelle

Pour supporter plus de 500 ambulances et les pics de requêtes, exécuter plusieurs instances de l’API derrière un répartiteur de charge. L’API étant sans état de session local, ses instances peuvent être ajoutées ou retirées selon la charge. Configurer des limites de ressources et une montée en charge basée sur le CPU et le nombre de requêtes. En production, utiliser une base MySQL managée avec haute disponibilité, stockage évolutif et connexions dimensionnées pour le nombre d’instances ; surveiller la capacité avant d’augmenter les ressources.

### Supervision

Centraliser les journaux de l’API et de la base, et collecter les métriques de disponibilité, latence, erreurs, CPU, mémoire, connexions et stockage. Ajouter des contrôles de santé et des alertes sur les erreurs, les temps de réponse élevés, l’indisponibilité ou le manque d’espace. Restreindre l’accès aux journaux et éviter d’y enregistrer des données sensibles.

### Sauvegardes et reprise

Activer les sauvegardes automatiques chiffrées de la base, quotidiennes, avec une rétention définie selon les besoins métier. Conserver les sauvegardes hors de l’instance de base et activer les journaux nécessaires à une restauration à un instant donné. Tester régulièrement la restauration dans un environnement isolé et documenter les étapes de reprise. Le volume Docker du Compose local n’est pas une sauvegarde.
