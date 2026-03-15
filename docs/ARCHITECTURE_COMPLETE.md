# Documentation Complète - Mini Football Manager

## Table des matières
1. [Vue d'ensemble](#vue-densemble)
2. [Architecture globale](#architecture-globale)
3. [Flux de données](#flux-de-données)
4. [Composant C : Traitement CSV](#composant-c-traitement-csv)
5. [Composant Java : Application CLI](#composant-java-application-cli)
6. [Structures de données](#structures-de-données)
7. [Fonctionnalités détaillées](#fonctionnalités-détaillées)
8. [Flux d'exécution complet](#flux-dexécution-complet)

---

## Vue d'ensemble

Le projet est une application de gestion de football en ligne de commande (CLI) qui combine :
- **C** : Pour le traitement efficace de gros fichiers CSV
- **Java** : Pour l'interface utilisateur et la logique métier

**Principe** : Le C traite le CSV brut et génère des fichiers structurés. Java lit ces fichiers et offre une interface interactive.

---

## Architecture globale

```
┌─────────────────┐
│  CSV brut       │
│  (2856 lignes)  │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  process_csv.c  │  ← Programme C qui parse et structure
│  (gcc compile)  │
└────────┬────────┘
         │
         ▼
┌─────────────────┐     ┌──────────────────┐
│ players_data.txt│     │competitions_data.│
│ (joueurs)       │     │txt (équipes)     │
└────────┬────────┘     └────────┬─────────┘
         │                       │
         └───────────┬───────────┘
                     ▼
         ┌───────────────────────┐
         │  FootballManager.java │  ← Application Java
         │  (CLI interactive)    │
         └───────────────────────┘
```

---

## Flux de données

### Étape 1 : Fichier source CSV
- **Fichier** : `data/players_data_light-2024_2025.csv`
- **Contenu** : 2856 lignes de données de joueurs
- **Format** : CSV avec champs séparés par virgules, certains entre guillemets

### Étape 2 : Traitement par le C
Le programme C (`process_csv.c`) :
1. Parse le CSV ligne par ligne
2. Extrait les champs importants (34 champs par joueur)
3. Crée des structures `Player`, `Team`, `Competition`
4. Écrit deux fichiers structurés :
   - `data/players_data.txt` : Tous les joueurs avec leurs stats
   - `data/competitions_data.txt` : Championnats → Équipes → IDs joueurs

### Étape 3 : Chargement par Java
L'application Java :
1. Vérifie si les fichiers structurés existent
2. Si non, compile et exécute automatiquement le C
3. Lit les fichiers structurés
4. Reconstruit les structures en mémoire (HashMap, List)
5. Offre l'interface CLI

---

## Composant C : Traitement CSV

### Structure du code (`src/c/process_csv.c`)

#### 1. Structures de données C

```c
typedef struct {
    int id;
    char name[MAX_NAME];
    char position[50];
    char squad[MAX_TEAM];      // Nom de l'équipe
    char comp[MAX_COMP];        // Nom du championnat
    int mp;                     // Matches joués
    int gls;                    // Buts
    int ast;                    // Passes décisives
    // ... 30+ autres champs de statistiques
} Player;

typedef struct {
    char name[MAX_TEAM];
    char comp[MAX_COMP];
    int player_count;
    int player_ids[MAX_PLAYERS_PER_TEAM];  // IDs seulement (léger)
} Team;

typedef struct {
    char name[MAX_COMP];
    int team_count;
    Team teams[MAX_TEAMS];
} Competition;
```

**Pourquoi des IDs au lieu de structures complètes dans Team ?**
- Réduit la mémoire (évite la duplication)
- Les joueurs sont stockés une seule fois dans `all_players[]`

#### 2. Fonction principale : `process_csv()`

**Algorithme** :
```
1. Ouvrir le fichier CSV
2. Lire et ignorer la ligne d'en-tête
3. Pour chaque ligne de données :
   a. Parser la ligne (gérer les guillemets)
   b. Extraire les champs importants
   c. Créer un Player et l'ajouter à all_players[]
   d. Trouver/créer le Competition correspondant
   e. Trouver/créer le Team dans cette Competition
   f. Ajouter l'ID du joueur au Team
4. Fermer le fichier
```

**Détails du parsing** :
- Fonction `parse_csv_line()` : Gère les champs entre guillemets
- Utilise un buffer et un état `in_quotes`
- Sépare par virgules, sauf si entre guillemets

#### 3. Fonction : `write_all_data()`

Écrit deux fichiers :

**`players_data.txt`** :
```
Format : id|rk|name|nation|position|squad|comp|age|born|mp|starts|min|gls|ast|g_plus_a|xG|xAG|...
Exemple : 1|1|Max Aarons|eng ENG|DF|Bournemouth|eng Premier League|24.0|2000|3|1|86|0|0|0|...
```

**`competitions_data.txt`** :
```
Ligne 1 : nombre_de_championnats
Pour chaque championnat :
  nom_championnat|nombre_equipes
  Pour chaque équipe :
    nom_equipe|nombre_joueurs|id1|id2|id3|...
```

**Pourquoi ce format ?**
- Facile à parser en Java (split par `|`)
- Structure hiérarchique claire
- Évite la duplication de données

---

## Composant Java : Application CLI

### Structure du code (fichiers séparés)

Le code Java est organisé en plusieurs classes pour une meilleure modularité :

#### 1. Classes de données (`src/Player.java`, `src/Team.java`, `src/Competition.java`)

**`Player.java`** : Classe qui représente un joueur
- Tous les champs du CSV (34 champs simplifiés)
- Méthode `getScore()` : Calcule un score pour le classement
- Méthode `getDetailedStats()` : Formatage des stats pour affichage
- Méthode `toString()` : Représentation textuelle du joueur

**`Team.java`** : Classe qui représente une équipe
- `name` : Nom de l'équipe
- `comp` : Championnat
- `players` : Liste des joueurs (références vers Player)

**`Competition.java`** : Classe qui représente un championnat
- `name` : Nom du championnat
- `teams` : Liste des équipes

#### 2. Classe de chargement des données (`src/DataLoader.java`)

**Responsabilité** : Gérer le traitement CSV et le chargement des données

**Variables d'instance** :
```java
private Map<Integer, Player> allPlayers;    // Tous les joueurs (ID → Player)
private List<Competition> competitions;      // Tous les championnats
```

**Pourquoi une Map pour les joueurs ?**
- Accès rapide par ID : `allPlayers.get(id)`
- Évite de parcourir toute la liste

**Méthodes principales** :
- `processCSVIfNeeded()` : Vérifie et traite le CSV si nécessaire
- `compileCProgram()` : Compile automatiquement le programme C
- `loadAllPlayers()` : Charge tous les joueurs depuis `players_data.txt`
- `loadCompetitions()` : Charge les championnats et équipes depuis `competitions_data.txt`
- `loadAllData()` : Point d'entrée pour charger toutes les données

#### 3. Classe de simulation de matchs (`src/MatchSimulator.java`)

**Responsabilité** : Gérer la simulation des matchs entre équipes

**Méthodes principales** :
- `simulateMatch()` : Simule un match entre deux équipes
- `calculateTeamAttack()` : Calcule la force offensive d'une équipe
- `calculateTeamDefense()` : Calcule la force défensive d'une équipe

#### 4. Classe principale : `FootballManager` (`src/FootballManager.java`)

**Responsabilité** : Interface utilisateur et orchestration

**Variables d'instance** :
```java
private List<Competition> competitions;      // Tous les championnats
private Map<Integer, Player> allPlayers;    // Tous les joueurs (ID → Player)
private List<Player> myTeam;                // Équipe personnalisée de l'utilisateur
private Scanner inputScanner;                // Pour lire l'input utilisateur
private DataLoader dataLoader;               // Gestionnaire de données
private MatchSimulator matchSimulator;       // Simulateur de matchs
```

**Méthodes principales** :
- `loadAllData()` : Délègue le chargement à `DataLoader`
- `showMainMenu()` : Affiche le menu principal
- `browseCompetitions()` : Navigation dans les championnats
- `showRanking()` : Affichage du classement des joueurs
- `viewMyTeam()` : Gestion de l'équipe personnalisée
- `playMatch()` : Lance un match avec mon équipe
- `playMatchBetweenTeams()` : Lance un match entre deux équipes existantes

#### 5. Fonction : `processCSVIfNeeded()` (dans `DataLoader.java`)

**Logique** :
```
1. Vérifier si players_data.txt et competitions_data.txt existent
2. Si OUI → return true (déjà traité)
3. Si NON :
   a. Vérifier si le CSV existe
   b. Compiler process_csv.c si process_csv.exe n'existe pas
   c. Exécuter process_csv.exe avec le CSV
   d. Vérifier que les fichiers ont été créés
```

**Compilation automatique du C** :
- Utilise `ProcessBuilder` pour exécuter `gcc`
- Compile `src/c/process_csv.c` → `data/process_csv.exe`
- Gère les erreurs de compilation

#### 6. Fonction : `loadAllPlayers()` (dans `DataLoader.java`)

**Algorithme** :
```
1. Ouvrir players_data.txt
2. Lire la première ligne (nombre de joueurs)
3. Pour chaque ligne suivante :
   a. Split par "|"
   b. Vérifier qu'il y a 34 champs
   c. Parser chaque champ (int, double, String)
   d. Créer un objet Player
   e. L'ajouter à allPlayers Map avec son ID comme clé
```

**Gestion des types** :
- Fonction `parseInt()` : Parse int, mais gère aussi les doubles ("0.00" → 0)
- Utilise `Integer.parseInt()` puis `Double.parseDouble()` en fallback

#### 7. Fonction : `loadCompetitions()` (dans `DataLoader.java`)

**Algorithme** :
```
1. Ouvrir competitions_data.txt
2. Lire le nombre de championnats
3. Pour chaque championnat :
   a. Lire nom|nombre_equipes
   b. Créer un Competition
   c. Pour chaque équipe :
      - Lire nom_equipe|nombre_joueurs|id1|id2|...
      - Créer un Team
      - Pour chaque ID :
        * Récupérer le Player depuis allPlayers Map
        * L'ajouter à team.players
      - Ajouter le Team au Competition
   d. Ajouter le Competition à la liste
```

**Reconstruction de la hiérarchie** :
- Les fichiers stockent seulement les IDs
- Java reconstruit les références complètes en utilisant la Map

#### 8. Menu principal et navigation (dans `FootballManager.java`)

**Structure en boucles imbriquées** :
```
Menu principal
  ├─> Parcourir championnats
  │     ├─> Liste des championnats
  │     └─> Parcourir équipes
  │           ├─> Liste des équipes
  │           └─> Voir joueurs
  │                 ├─> Liste des joueurs
  │                 └─> Stats d'un joueur
  │                       └─> Ajouter à mon équipe
  ├─> Classement joueurs
  │     ├─> Tri par score (défaut)
  │     ├─> Tri par buts
  │     └─> Tri par passes
  ├─> Voir mon équipe
  │     ├─> Ajouter joueurs
  │     ├─> Retirer joueurs
  │     └─> Jouer un match (si 11 joueurs)
  └─> Match entre équipes existantes
```

**Gestion des choix** :
- Utilise `Scanner.nextInt()` pour les choix numériques
- Boucles `while(true)` avec `break` pour revenir au menu précédent
- Choix 0 = Retour

#### 9. Système de classement (dans `FootballManager.java`)

**Tri par score (défaut)** :
```java
sortedPlayers.sort((p1, p2) -> Double.compare(p2.getScore(), p1.getScore()));
```

**Calcul du score** :
```java
public double getScore() {
    return (gls * 3.0) + (ast * 2.0) + (xG * 1.5) + (xAG * 1.0) + 
           (tkl * 0.5) + (cmp_pct * 0.1) - (crdR * 2.0) - (crdY * 0.5);
}
```

**Tri par buts** :
```java
sortedPlayers.sort((p1, p2) -> {
    int butsCompare = Integer.compare(p2.gls, p1.gls);  // Décroissant
    if (butsCompare != 0) return butsCompare;
    return Integer.compare(p1.mp, p2.mp);  // En cas d'égalité, moins de matchs = mieux
});
```

#### 10. Système de match (dans `MatchSimulator.java`)

**Fonction : `simulateMatch()`**

**Calcul des forces** :
```java
double team1Attack = calculateTeamAttack(team1);
double team1Defense = calculateTeamDefense(team1);
```

**Calcul de l'attaque** :
- Buts × 2.0
- Passes décisives × 1.5
- xG × 1.2
- Tirs et actions créatrices
- Moyenne par joueur

**Calcul de la défense** :
- Tacles × 1.0
- Tacles gagnés × 1.5
- Interceptions × 1.2
- Blocages et dégagements
- Pénalités pour cartons
- Moyenne par joueur

**Simulation du match** :
```java
for (int minute = 0; minute < 90; minute += 5) {
    // Probabilité de but = (attaque / (attaque + défense adverse)) × 0.15
    double chance = (team1Attack / (team1Attack + team2Defense)) * 0.15;
    if (rand.nextDouble() < chance) {
        // BUT ! Sélectionner un joueur aléatoire comme buteur
    }
}
```

**Pourquoi cette formule ?**
- Plus l'attaque est forte vs défense faible = plus de chances
- Le facteur 0.15 contrôle la fréquence des buts
- Random pour l'imprévisibilité

---

## Structures de données

### En mémoire (Java)

**`allPlayers`** : `Map<Integer, Player>`
- Clé : ID du joueur
- Valeur : Objet Player complet
- Usage : Accès rapide par ID

**`competitions`** : `List<Competition>`
- Liste ordonnée des championnats
- Chaque Competition contient une `List<Team>`
- Chaque Team contient une `List<Player>`

**`myTeam`** : `List<Player>`
- Équipe personnalisée de l'utilisateur
- Maximum 11 joueurs
- Vérification de doublons par ID

### Sur disque (fichiers)

**`players_data.txt`** :
- Format : Ligne par ligne, séparé par `|`
- Ligne 1 : Nombre total de joueurs
- Lignes suivantes : Un joueur par ligne (34 champs)

**`competitions_data.txt`** :
- Format hiérarchique avec séparateurs `|`
- Structure : Championnat → Équipes → IDs joueurs

---

## Fonctionnalités détaillées

### 1. Parcourir les championnats

**Flux** :
1. Afficher tous les championnats avec stats (nb équipes, nb joueurs)
2. Utilisateur choisit un championnat
3. Afficher toutes les équipes de ce championnat
4. Utilisateur choisit une équipe
5. Afficher tous les joueurs de l'équipe
6. Options : Voir stats d'un joueur ou ajouter à mon équipe

**Implémentation** :
- Fonction récursive avec boucles `while(true)`
- Choix 0 pour revenir en arrière
- Affichage formaté avec numéros

### 2. Classement des joueurs

**Tri disponible** :
- Par score (défaut) : Score calculé multi-critères
- Par buts : Décroissant, puis par matchs joués (croissant)
- Par passes : Décroissant, puis par matchs joués (croissant)

**Affichage** :
- Tableau formaté avec colonnes alignées
- Rang | Nom | Équipe | Matchs | Buts | Passes
- Limité à 50 joueurs pour l'affichage

**Filtrage par position** :
- Option pour filtrer (DF, MF, FW, GK)
- Utilise `position.contains(filter)`

### 3. Gestion de mon équipe

**Ajout de joueurs** :
- Vérifie que l'équipe n'est pas complète (max 11)
- Vérifie qu'il n'y a pas de doublon (par ID)
- Affiche le nombre actuel de joueurs

**Sélection d'équipe existante** :
- Navigation championnat → équipe
- Ajoute automatiquement les 11 premiers joueurs
- Remplace l'équipe actuelle

**Affichage** :
- Liste numérotée des joueurs
- Options : Voir stats, Retirer, Jouer un match

### 4. Système de match

**Deux types de matchs** :

**A. Mon équipe vs Équipe adverse** :
1. Vérifier que mon équipe a 11 joueurs
2. Choisir une équipe adverse (avec 11+ joueurs)
3. Sélectionner 11 joueurs de l'équipe adverse
4. Simuler le match

**B. Équipe existante vs Équipe existante** :
1. Choisir championnat → équipe 1
2. Sélectionner 11 joueurs de l'équipe 1
3. Choisir championnat → équipe 2
4. Sélectionner 11 joueurs de l'équipe 2
5. Simuler le match

**Sélection des 11 joueurs** :
- Affichage de tous les joueurs disponibles
- Sélection manuelle joueur par joueur
- Option 'f' pour compléter automatiquement avec les meilleurs (par score)
- Vérification qu'exactement 11 joueurs sont sélectionnés

**Simulation** :
- 90 minutes simulées (boucle de 0 à 90, pas de 5)
- Probabilité de but basée sur le ratio attaque/défense
- Événements enregistrés avec minute et buteur
- Affichage du score final et du résultat
- Option "Revanche" pour rejouer le même match

---

## Flux d'exécution complet

### Au démarrage de l'application

```
1. Créer instance FootballManager
   ├─> Initialiser les collections vides
   ├─> Créer Scanner pour input
   ├─> Créer instance DataLoader
   └─> Créer instance MatchSimulator

2. Appeler loadAllData() (délègue à DataLoader)
   ├─> DataLoader.processCSVIfNeeded()
   │   ├─> Vérifier si fichiers existent
   │   ├─> Si NON : compiler et exécuter le C
   │   └─> Vérifier que fichiers créés
   ├─> DataLoader.loadAllPlayers()
   │   ├─> Ouvrir players_data.txt
   │   ├─> Parser chaque ligne
   │   └─> Remplir allPlayers Map
   └─> DataLoader.loadCompetitions()
       ├─> Ouvrir competitions_data.txt
       ├─> Parser hiérarchie
       └─> Reconstruire références Player dans Teams

3. Récupérer données depuis DataLoader
   ├─> allPlayers = dataLoader.getAllPlayers()
   └─> competitions = dataLoader.getCompetitions()

4. Afficher menu principal
5. Attendre choix utilisateur
```

### Lors d'un ajout de joueur

```
1. Utilisateur choisit "Ajouter à mon équipe"
2. Appeler FootballManager.addToMyTeam(player)
   ├─> Vérifier myTeam.size() < 11
   ├─> Vérifier que joueur pas déjà présent (par ID)
   └─> Ajouter à myTeam
3. Afficher confirmation avec nombre actuel
```

### Lors d'un match

```
1. Vérifier que 11 joueurs sont sélectionnés
2. Calculer forces des équipes
   ├─> MatchSimulator.calculateTeamAttack() : Parcourt joueurs, somme stats offensives
   └─> MatchSimulator.calculateTeamDefense() : Parcourt joueurs, somme stats défensives
3. Simuler 90 minutes
   ├─> Pour chaque tranche de 5 minutes
   │   ├─> Calculer probabilité but équipe 1
   │   ├─> Si random < probabilité → BUT (enregistrer événement)
   │   ├─> Calculer probabilité but équipe 2
   │   └─> Si random < probabilité → BUT (enregistrer événement)
   └─> Compter buts totaux
4. Afficher résultat et événements
5. Proposer revanche
```

---

## Points techniques importants

### Gestion de la mémoire

**C** :
- Tableaux de taille fixe (`MAX_PLAYERS`, `MAX_TEAMS`)
- Stockage d'IDs dans Teams (pas de duplication)
- Libération automatique à la fin du programme

**Java** :
- Collections dynamiques (ArrayList, HashMap)
- Références vers objets (pas de duplication)
- Garbage collector gère la mémoire

### Gestion des erreurs

**C** :
- Vérification des retours de `fopen()`
- Messages d'erreur explicites
- Exit avec code d'erreur si problème

**Java** :
- Try-catch pour les exceptions
- Vérification d'existence des fichiers
- Messages d'erreur utilisateur-friendly
- Gestion des NumberFormatException (parsing)

### Performance

**Pourquoi C pour le CSV ?**
- Parsing plus rapide en C
- Gestion mémoire efficace
- Pas besoin de JVM pour cette étape

**Pourquoi Java pour l'interface ?**
- Collections riches (Map, List)
- Gestion facile des strings
- Scanner pour input utilisateur
- Multi-threading possible si besoin

---

## Extensions possibles

1. **Sauvegarde de l'équipe** : Écrire `myTeam` dans un fichier
2. **Historique des matchs** : Sauvegarder les résultats
3. **Statistiques d'équipe** : Calculer stats globales
4. **Export** : Générer rapports en texte/CSV
5. **Recherche** : Trouver joueurs par nom/critères

---

## Référence complète des fonctions majeures

### Fonctions C (`process_csv.c`)

#### `parse_csv_line(char *line, char *fields[], int max_fields)`
**Rôle** : Parser une ligne CSV en gérant les guillemets
**Paramètres** :
- `line` : Ligne CSV à parser
- `fields` : Tableau où stocker les champs extraits
- `max_fields` : Nombre maximum de champs
**Retour** : Nombre de champs extraits
**Algorithme** :
- Parcourt la ligne caractère par caractère
- Détecte les guillemets pour gérer les champs contenant des virgules
- Sépare par virgules sauf si entre guillemets
- Retourne le nombre de champs trouvés

#### `process_csv(const char *filename)`
**Rôle** : Fonction principale qui lit et traite le CSV
**Paramètres** :
- `filename` : Chemin vers le fichier CSV
**Algorithme** :
1. Ouvrir le fichier CSV
2. Lire et ignorer la ligne d'en-tête
3. Pour chaque ligne de données :
   - Parser la ligne avec `parse_csv_line()`
   - Extraire les champs importants (34 champs)
   - Créer un Player et l'initialiser
   - Trouver/créer le Competition correspondant
   - Trouver/créer le Team dans cette Competition
   - Ajouter l'ID du joueur au Team
4. Fermer le fichier
**Résultat** : Remplit `all_players[]` et `competitions[]`

#### `write_all_data()`
**Rôle** : Écrire les données structurées dans les fichiers texte
**Algorithme** :
1. Ouvrir `data/players_data.txt` en écriture
2. Écrire le nombre total de joueurs
3. Pour chaque joueur :
   - Écrire tous les champs séparés par `|` (34 champs)
4. Ouvrir `data/competitions_data.txt` en écriture
5. Écrire le nombre de championnats
6. Pour chaque championnat :
   - Écrire nom|nombre_equipes
   - Pour chaque équipe :
     - Écrire nom_equipe|nombre_joueurs|id1|id2|...
7. Fermer les fichiers

### Fonctions Java principales

#### `DataLoader.processCSVIfNeeded() : boolean` (dans `DataLoader.java`)
**Rôle** : Vérifier et traiter le CSV si nécessaire
**Retour** : `true` si succès, `false` si erreur
**Algorithme** :
1. Vérifier si `data/players_data.txt` et `data/competitions_data.txt` existent
2. Si OUI → retourner `true` (déjà traité)
3. Si NON :
   - Vérifier que le CSV existe
   - Compiler `src/c/process_csv.c` si `data/process_csv.exe` n'existe pas
   - Exécuter `data/process_csv.exe` avec le CSV en argument
   - Vérifier le code de retour
   - Vérifier que les fichiers ont été créés
**Appelée par** : `loadAllData()` au démarrage

#### `DataLoader.compileCProgram() : boolean` (dans `DataLoader.java`)
**Rôle** : Compiler le programme C automatiquement
**Retour** : `true` si compilation réussie
**Algorithme** :
1. Créer un `ProcessBuilder` avec `gcc src/c/process_csv.c -o data/process_csv.exe`
2. Démarrer le processus
3. Lire les erreurs de compilation
4. Attendre la fin avec `waitFor()`
5. Vérifier le code de retour
**Gestion d'erreurs** : Affiche les erreurs de compilation si échec

#### `DataLoader.loadAllPlayers() : void` (dans `DataLoader.java`)
**Rôle** : Charger tous les joueurs depuis `data/players_data.txt`
**Algorithme** :
1. Ouvrir `data/players_data.txt` avec Scanner
2. Lire la première ligne (nombre total de joueurs)
3. Pour chaque ligne suivante :
   - Split par `|` pour obtenir les champs
   - Vérifier qu'il y a au moins 34 champs
   - Parser chaque champ selon son type :
     - `parseInt()` : Parse int, gère aussi les doubles
     - `Double.parseDouble()` : Pour les doubles
     - String : Directement
   - Créer un objet Player
   - Remplir tous les champs (34 au total)
   - Ajouter à `allPlayers` Map avec `id` comme clé
**Gestion d'erreurs** : Try-catch pour FileNotFoundException et NumberFormatException

#### `DataLoader.loadCompetitions() : void` (dans `DataLoader.java`)
**Rôle** : Charger les championnats et équipes depuis `data/competitions_data.txt`
**Algorithme** :
1. Ouvrir `data/competitions_data.txt` avec Scanner
2. Lire le nombre de championnats
3. Pour chaque championnat :
   - Lire `nom|nombre_equipes`
   - Créer un objet Competition
   - Pour chaque équipe :
     - Lire `nom_equipe|nombre_joueurs|id1|id2|...`
     - Créer un objet Team
     - Pour chaque ID de joueur :
       - Récupérer le Player depuis `allPlayers.get(id)`
       - Si trouvé, l'ajouter à `team.players`
     - Ajouter le Team au Competition
   - Ajouter le Competition à la liste
**Point important** : Reconstruit les références complètes à partir des IDs

#### `FootballManager.browseCompetitions() : void` (dans `FootballManager.java`)
**Rôle** : Afficher la liste des championnats et permettre la navigation
**Algorithme** :
1. Boucle `while(true)` pour rester dans le menu
2. Afficher tous les championnats avec stats (nb équipes, nb joueurs)
3. Demander le choix utilisateur
4. Si choix 0 → `break` (retour)
5. Si choix valide → appeler `browseTeamsInCompetition(choice - 1)`
**Navigation** : Permet de revenir au menu précédent

#### `FootballManager.browseTeamsInCompetition(int compIdx) : void` (dans `FootballManager.java`)
**Rôle** : Afficher les équipes d'un championnat
**Paramètres** :
- `compIdx` : Index du championnat dans la liste
**Algorithme** :
1. Récupérer le Competition à l'index donné
2. Boucle `while(true)` pour le menu
3. Afficher toutes les équipes avec nombre de joueurs
4. Demander le choix utilisateur
5. Si choix 0 → `break` (retour)
6. Si choix valide → appeler `viewTeamPlayers(team)`

#### `FootballManager.viewTeamPlayers(Team team) : void` (dans `FootballManager.java`)
**Rôle** : Afficher les joueurs d'une équipe et permettre l'ajout à mon équipe
**Paramètres** :
- `team` : L'équipe dont on veut voir les joueurs
**Algorithme** :
1. Boucle `while(true)` pour le menu
2. Afficher "Votre équipe: X/11 joueurs"
3. Afficher la liste numérotée des joueurs
4. Options :
   - Numéro : Voir les stats du joueur
   - 'a' : Ajouter un joueur à mon équipe
   - '0' : Retour
5. Si 'a' : Demander le numéro et appeler `addToMyTeam()`
6. Si numéro : Appeler `viewPlayerStats()`

#### `FootballManager.viewPlayerStats(Player player) : void` (dans `FootballManager.java`)
**Rôle** : Afficher les statistiques détaillées d'un joueur
**Paramètres** :
- `player` : Le joueur dont on veut voir les stats
**Algorithme** :
1. Afficher les stats avec `player.getDetailedStats()`
2. Afficher "Votre équipe: X/11 joueurs"
3. Menu : "1. Ajouter à mon équipe" / "0. Retour"
4. Si choix 1 → appeler `addToMyTeam(player)`

#### `FootballManager.addToMyTeam(Player player) : void` (dans `FootballManager.java`)
**Rôle** : Ajouter un joueur à l'équipe personnalisée
**Paramètres** :
- `player` : Le joueur à ajouter
**Algorithme** :
1. Vérifier si `myTeam.size() >= 11`
   - Si OUI → Afficher erreur et retourner
2. Parcourir `myTeam` pour vérifier les doublons (par ID)
   - Si trouvé → Afficher erreur et retourner
3. Ajouter le joueur à `myTeam`
4. Afficher confirmation avec nombre actuel de joueurs

#### `FootballManager.viewMyTeam() : void` (dans `FootballManager.java`)
**Rôle** : Afficher et gérer l'équipe personnalisée
**Algorithme** :
1. Si équipe vide :
   - Afficher message
   - Menu : "1. Sélectionner une équipe existante" / "0. Retour"
   - Si choix 1 → appeler `selectExistingTeam()`
2. Si équipe non vide :
   - Afficher liste des joueurs
   - Menu :
     - "1. Voir statistiques d'un joueur"
     - "2. Retirer un joueur"
     - "3. Jouer un match" (si 11 joueurs)
     - "0. Retour"
   - Gérer les choix

#### `FootballManager.selectExistingTeam() : void` (dans `FootballManager.java`)
**Rôle** : Sélectionner une équipe existante et remplacer mon équipe
**Algorithme** :
1. Navigation championnat → équipe (comme `browseCompetitions()`)
2. Une fois l'équipe choisie :
   - Vider `myTeam` avec `myTeam.clear()`
   - Ajouter les 11 premiers joueurs (ou tous si moins de 11)
   - Afficher confirmation

#### `FootballManager.showRanking() : void` (dans `FootballManager.java`)
**Rôle** : Afficher le classement des joueurs avec options de tri
**Algorithme** :
1. Créer une liste de tous les joueurs
2. Trier par score (défaut)
3. Boucle `while(true)` pour le menu :
   - Afficher le tri actuel
   - Afficher tableau formaté (50 premiers)
   - Menu :
     - "1. Voir statistiques d'un joueur"
     - "2. Filtrer par position"
     - "3. Trier par nombre de buts"
     - "4. Trier par nombre de passes décisives"
     - "0. Retour"
   - Gérer les choix :
     - Choix 3 : Trier par buts (décroissant, puis matchs croissant)
     - Choix 4 : Trier par passes (décroissant, puis matchs croissant)

#### `FootballManager.showRankingByPosition(List<Player> sortedPlayers, String position) : void` (dans `FootballManager.java`)
**Rôle** : Afficher le classement filtré par position
**Paramètres** :
- `sortedPlayers` : Liste déjà triée
- `position` : Position à filtrer (DF, MF, FW, GK)
**Algorithme** :
1. Filtrer les joueurs dont `position.contains(filter)`
2. Afficher tableau formaté (30 premiers)
3. Attendre Entrée pour continuer

#### `FootballManager.playMatch() : void` (dans `FootballManager.java`)
**Rôle** : Jouer un match avec mon équipe vs une équipe adverse
**Algorithme** :
1. Vérifier que mon équipe a 11 joueurs
2. Afficher toutes les équipes avec 11+ joueurs
3. Demander le choix de l'équipe adverse
4. Appeler `selectPlayersForMatch()` pour sélectionner 11 joueurs
5. Appeler `simulateMatch()` avec mon équipe et les 11 joueurs sélectionnés

#### `FootballManager.playMatchBetweenTeams() : void` (dans `FootballManager.java`)
**Rôle** : Jouer un match entre deux équipes existantes
**Algorithme** :
1. Appeler `selectTeamForMatch("premiere")` pour équipe 1
2. Appeler `selectTeamForMatch("seconde")` pour équipe 2
3. Vérifier que ce ne sont pas les mêmes équipes
4. Appeler `selectPlayersForMatch()` pour chaque équipe (11 joueurs)
5. Appeler `simulateMatch()` avec les deux équipes

#### `FootballManager.selectTeamForMatch(String ordre) : Team` (dans `FootballManager.java`)
**Rôle** : Sélectionner une équipe pour un match (avec navigation)
**Paramètres** :
- `ordre` : "premiere" ou "seconde" (pour l'affichage)
**Retour** : L'équipe sélectionnée ou `null` si annulé
**Algorithme** :
1. Boucle `while(true)` :
   - Afficher liste des championnats
   - Demander choix
   - Afficher équipes du championnat (seulement celles avec 11+ joueurs)
   - Demander choix équipe
   - Retourner l'équipe sélectionnée

#### `FootballManager.selectPlayersForMatch(Team team, String teamName) : List<Player>` (dans `FootballManager.java`)
**Rôle** : Sélectionner 11 joueurs parmi une équipe
**Paramètres** :
- `team` : L'équipe dont on veut sélectionner les joueurs
- `teamName` : Nom de l'équipe (pour affichage)
**Retour** : Liste de 11 joueurs ou `null` si annulé
**Algorithme** :
1. Créer liste `selected` et tableau `selectedIndices[]`
2. Boucle `while(selected.size() < 11)` :
   - Afficher tous les joueurs avec marqueur [SELECTIONNE]
   - Afficher "Joueurs sélectionnés: X/11"
   - Demander choix :
     - Numéro : Ajouter le joueur à la sélection
     - 'f' : Compléter automatiquement avec les meilleurs restants
3. Si moins de 11 → retourner `null`
4. Retourner la liste de 11 joueurs

#### `MatchSimulator.simulateMatch(List<Player> team1, List<Player> team2, String team1Name, String team2Name) : void` (dans `MatchSimulator.java`)
**Rôle** : Simuler un match entre deux équipes
**Paramètres** :
- `team1`, `team2` : Les deux équipes (listes de 11 joueurs)
- `team1Name`, `team2Name` : Noms des équipes (pour affichage)
**Algorithme** :
1. Calculer forces :
   - `team1Attack = calculateTeamAttack(team1)`
   - `team1Defense = calculateTeamDefense(team1)`
   - `team2Attack = calculateTeamAttack(team2)`
   - `team2Defense = calculateTeamDefense(team2)`
2. Initialiser scores à 0
3. Boucle simulation (0 à 90 minutes, pas de 5) :
   - Calculer probabilité but équipe 1 : `(attaque1 / (attaque1 + défense2)) × 0.15`
   - Si random < probabilité → BUT équipe 1 (enregistrer événement)
   - Calculer probabilité but équipe 2 : `(attaque2 / (attaque2 + défense1)) × 0.15`
   - Si random < probabilité → BUT équipe 2 (enregistrer événement)
4. Afficher résultat final
5. Afficher événements clés (5 premiers)
6. Proposer revanche (si choix 1 → rappeler `simulateMatch()`)

#### `MatchSimulator.calculateTeamAttack(List<Player> team) : double` (dans `MatchSimulator.java`)
**Rôle** : Calculer la force offensive d'une équipe
**Paramètres** :
- `team` : Liste des joueurs de l'équipe
**Retour** : Score d'attaque (moyenne par joueur)
**Formule** :
```
attaque = 0
Pour chaque joueur :
  attaque += buts × 2.0
  attaque += passes_décisives × 1.5
  attaque += xG × 1.2
  attaque += tirs × 0.1
  attaque += tirs_cadrés × 0.2
  attaque += actions_créatrices × 0.15
attaque = attaque / nombre_joueurs
```

#### `MatchSimulator.calculateTeamDefense(List<Player> team) : double` (dans `MatchSimulator.java`)
**Rôle** : Calculer la force défensive d'une équipe
**Paramètres** :
- `team` : Liste des joueurs de l'équipe
**Retour** : Score de défense (moyenne par joueur, minimum 0)
**Formule** :
```
défense = 0
Pour chaque joueur :
  défense += tacles × 1.0
  défense += tacles_gagnés × 1.5
  défense += interceptions × 1.2
  défense += blocages × 1.0
  défense += dégagements × 0.8
  défense -= cartons_jaunes × 0.5
  défense -= cartons_rouges × 2.0
défense = max(0, défense / nombre_joueurs)
```

#### `FootballManager.run() : void` (dans `FootballManager.java`)
**Rôle** : Point d'entrée principal de l'application
**Algorithme** :
1. Afficher "Chargement des données..."
2. Appeler `loadAllData()`
3. Afficher statistiques (nb championnats, équipes, joueurs)
4. Boucle `while(true)` :
   - Appeler `showMainMenu()`
   - Lire choix utilisateur
   - Switch sur le choix :
     - 1 → `browseCompetitions()`
     - 2 → `showRanking()`
     - 3 → `viewMyTeam()`
     - 4 → `playMatchBetweenTeams()`
     - 5 → Quitter

---

## Conclusion

Le projet utilise la complémentarité C/Java :
- **C** : Traitement efficace de données brutes
- **Java** : Interface utilisateur et logique métier

L'architecture sépare clairement :
- Traitement des données (C)
- Stockage structuré (fichiers texte)
- Interface utilisateur (Java)

Cette séparation permet :
- Maintenance facile
- Performance optimale
- Extensibilité

