# Hero-team

Une API REST pour un jeu de rôle au tour par tour, réalisée comme projet de synthèse du cours **420-310-MV**. Les joueurs créent un compte, construisent des héros, se rassemblent dans des lobbies, choisissent un héros et lancent une partie ensemble.

L'API est écrite en Java 21 avec Jersey (JAX-RS) sur un serveur Grizzly intégré. Toutes les données sont gardées **en mémoire** : tout est perdu quand le serveur s'arrête.

## Fonctionnalités

| Module | Rôle |
|---|---|
| `player` | Création de compte et profil du joueur (mots de passe hachés avec Argon2) |
| `session` | Connexion qui renvoie un jeton JWT |
| `hero` | Créer un héros, lister ses héros, consulter une fiche, équiper et retirer une arme ou une armure, ajouter un objet à l'inventaire |
| `equipmentV2` | Catalogue d'équipement en lecture seule |
| `lobby` | Lister les lobbies disponibles, en consulter un, le rejoindre, le quitter et choisir son héros |
| `game` | Lancer une partie à partir d'un lobby et la consulter |
| `combat`, `dice` | Règles de combat et lancers de dés utilisés par la partie |
| `shared` | Éléments communs de l'API (`ApiException`, gestion des erreurs, extraction du jeton) |

## Prérequis

- Java 21
- Maven 3.9 ou plus
- Une variable d'environnement `JWT_SECRET` (n'importe quelle chaîne non vide). Le serveur refuse de démarrer sans elle.

## Lancer le serveur

```bash
# macOS / Linux
export JWT_SECRET=change-me-to-a-long-random-secret-of-at-least-32-chars
mvn compile exec:java

# Windows (PowerShell)
$env:JWT_SECRET =change-me-to-a-long-random-secret-of-at-least-32-chars
mvn compile exec:java
```

Tu peux aussi lancer la classe `Main` depuis IntelliJ, après avoir ajouté `JWT_SECRET` à ses variables d'environnement.

Le serveur écoute sur le port `8080`. Change-le avec la variable d'environnement `PORT`. Le message de démarrage affiche `http://0.0.0.0:8080/`, mais le navigateur ne peut pas ouvrir `0.0.0.0` : utilise plutôt `http://localhost:8080/`.

Deux avertissements Jersey au démarrage sont sans conséquence et peuvent être ignorés :
`jakarta.activation.DataSource ... was not found` et `JAX-B API not found. WADL feature is disabled`.

## Lancer les tests

```bash
mvn test
```

Les tests utilisent JUnit 5, Truth, Mockito, le cadre de test de Jersey et ArchUnit. Ils sont dans `test/runtime`, avec la même organisation que `src/runtime`.

## Authentification

1. Crée un compte avec `POST /players`.
2. Connecte-toi avec `POST /sessions` et un corps JSON `{ "email": "...", "password": "..." }`. La réponse (`201`) contient `playerId` et `token`.
3. Envoie le jeton dans chacune des autres requêtes :

```
Authorization: Bearer <jeton>
```

Un jeton absent ou invalide donne `401 NOT_AUTHENTICATED`.

Les erreurs sont renvoyées en JSON avec un code `error` et un `message`.

## Routes

Toutes les routes, sauf `POST /players`, `POST /sessions` et le catalogue d'équipement, demandent l'en-tête `Authorization`.

### Joueurs et sessions

| Méthode | Route | Rôle |
|---|---|---|
| `POST` | `/players` | Créer un compte |
| `GET` | `/players/{playerId}` | Consulter un profil de joueur |
| `POST` | `/sessions` | Se connecter et obtenir un jeton |

### Héros

| Méthode | Route | Rôle |
|---|---|---|
| `POST` | `/heroes` | Créer un héros |
| `GET` | `/heroes` | Lister ses héros |
| `GET` | `/heroes/{heroId}` | Consulter la fiche d'un héros |
| `PUT` | `/heroes/{heroId}/weapon` | Équiper une arme |
| `DELETE` | `/heroes/{heroId}/weapon` | Retirer l'arme |
| `PUT` | `/heroes/{heroId}/armor` | Équiper une armure |
| `DELETE` | `/heroes/{heroId}/armor` | Retirer l'armure |
| `POST` | `/heroes/{heroId}/inventory` | Ajouter un objet à l'inventaire |

Exemple de corps pour créer un héros :

```json
{
  "name": "Thorin",
  "species": "DWARF",
  "heroClass": "WARRIOR",
  "abilities": {
    "strength": 15, "dexterity": 12, "constitution": 14,
    "intelligence": 8, "wisdom": 10, "charisma": 10
  }
}
```

Règles en bref : le nom est unique dans tout le jeu, de 2 à 30 lettres et espaces ; les espèces sont `HUMAN`, `ELF`, `DWARF` et `ORC` ; les classes sont `WARRIOR` et `RANGER` ; chaque caractéristique est choisie entre 3 et 18, puis le bonus d'espèce s'ajoute (jamais au-dessus de 20).

### Équipement

| Méthode | Route | Rôle |
|---|---|---|
| `GET` | `/equipment` | Catalogue d'équipement |
| `GET` | `/equipment/{equipmentId}` | Détail d'un objet |

### Lobbies

| Méthode | Route | Rôle |
|---|---|---|
| `GET` | `/lobbies` | Lister les lobbies disponibles |
| `GET` | `/lobbies/{lobbyId}` | Consulter un lobby |
| `POST` | `/lobbies/{lobbyId}/players` | Rejoindre un lobby |
| `PUT` | `/lobbies/{lobbyId}/players/{playerId}/hero` | Choisir son héros (`{ "heroId": "h-1" }`) |
| `DELETE` | `/lobbies/{lobbyId}/players/{playerId}` | Quitter un lobby |

### Parties

| Méthode | Route | Rôle |
|---|---|---|
| `POST` | `/lobbies/{lobbyId}/game` | Lancer la partie d'un lobby |
| `GET` | `/games/{gameId}` | Consulter une partie |

## Architecture

Chaque module suit les mêmes couches, avec des dépendances qui pointent vers le domaine :

```
api  ──►  application  ──►  domain  ◄──  infrastructure
```

- `domain` : entités, objets valeur, interfaces de dépôt et règles métier. Il ne dépend ni du web ni du stockage.
- `application` : un cas d'utilisation par action, avec ses objets de commande et de sortie.
- `infrastructure` : implémentations des dépôts (pour l'instant en mémoire).
- `api` : ressources JAX-RS, objets de requête et convertisseurs d'exceptions.

Chaque module a une classe `Installer` qui enregistre sa ressource, ses convertisseurs et ses dépendances auprès de Jersey. `runtime.config.ApplicationContext` crée les dépôts partagés et appelle les installateurs ; `Main` démarre le serveur avec lui.

```
src/runtime/
├── combat/  config/  dice/  shared/
├── equipmentV2/  game/  hero/  lobby/  player/  session/
test/runtime/          # les tests reprennent l'organisation ci-dessus
files/                 # énoncé du projet (PDF) et répartition des rôles
```

## Équipe

Manuel, Juba, Madhav, Béni et Diego. La répartition du travail est dans `files/roles.txt`, et l'énoncé dans `files/Projet_de_session_API_RPG_A26.pdf`.
