# Demo Spring Boot

L'application Spring Boot s'exécute **localement**. Seuls MariaDB et phpMyAdmin
sont lancés dans Docker.

## Prérequis

- Java 21
- Docker et Docker Compose

## Démarrage

Depuis la racine du projet :

```bash
docker "compose up -d mariadb phpmyadmin" ou "docker compose up" ou "docker compose up -d"
./mvnw spring-boot:run
```

Sous Windows, utiliser `mvnw.cmd` à la place de `./mvnw`.

L'application est disponible sur http://localhost:8080 et phpMyAdmin sur
http://localhost:8081. Utiliser `localhost` dans le navigateur plutôt que
`0.0.0.0`.

## Authentification

Les endpoints protégés nécessitent un JWT. Aucun utilisateur n'est créé au
démarrage : créez d'abord un compte avec la route d'inscription.

Créer un compte :

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"monutilisateur","email":"moi@example.com","password":"mon-mot-de-passe"}'
```

Obtenir un token :

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"monutilisateur","email":"moi@example.com","password":"mon-mot-de-passe"}'
```

Puis appeler le tableau de bord `/api/dashboard` avec la valeur du champ `token` retourné :

```bash
curl http://localhost:8080/api/dashboard \
  -H 'Authorization: Bearer VOTRE_TOKEN'
```

## Connexion à la base

La configuration locale par défaut est déjà définie dans
`src/main/resources/application.properties` :

- hôte : `localhost`
- port : `3306`
- base : `spring_db`
- utilisateur : `spring_user`
- mot de passe : `spring_password`

Dans phpMyAdmin, utiliser le serveur `mariadb` avec ces mêmes identifiants.

## Requêtes SQL sans JPA

L'exemple `GET /api/users/sql-user-profile?username=admin` utilise
`JdbcTemplate`, situé dans `Repository/User/JdbcUserRepository.java`.
La requête SQL et le mapping des colonnes sont écrits manuellement ; le `?`
est remplacé par un paramètre lié, ce qui évite de concaténer une entrée
utilisateur dans le SQL. Le chemin reste `Controller -> Service -> Repository`.

Cette approche ne crée pas d'entité ORM : `UserProfileQueryDTO` est seulement
une projection du résultat. L'application conserve toutefois ses repositories
JPA existants pour les autres fonctionnalités ; cet exemple montre comment
introduire une requête JDBC ciblée sans en dépendre.

## Arrêt

```bash
docker compose down
```

Les données MariaDB sont conservées dans le volume Docker `mariadb_data`.
