# Mini Football Manager

Un gestionnaire de football léger en ligne de commande, combinant C et Java pour une gestion efficace des données.

## Description

Cette application permet de :
- Parcourir les championnats et équipes
- Consulter le classement des joueurs
- Gérer son équipe personnelle
- Simuler des matchs entre équipes existantes

Le programme utilise C pour traiter efficacement les fichiers CSV volumineux, puis Java pour l'interface utilisateur interactive.

## Prérequis

- Java 8 ou supérieur
- GCC (pour compiler le code C)
- Windows (scripts .bat fournis)

## Installation et exécution

1. **Compiler le code C :**
   ```
   gcc src/c/process_csv.c -o data/process_csv.exe
   ```

2. **Compiler le code Java :**
   ```
   javac -d build src/*.java
   ```

3. **Lancer l'application :**
   - Double-cliquez sur `Lancer.bat`
   - Ou exécutez `java -cp build FootballManager`

## Structure du projet

- `src/` : Code source Java
- `src/c/` : Code source C pour le traitement CSV
- `data/` : Fichiers de données (CSV brut et fichiers traités)
- `build/` : Artefacts de compilation Java
- `docs/` : Documentation complète
- `scripts/` : Scripts d'exécution

## Fonctionnalités

- **Parcourir les championnats** : Liste des ligues avec statistiques
- **Classement des joueurs** : Tri par note globale
- **Gestion d'équipe** : Sélection et visualisation de joueurs
- **Simulation de matchs** : Affrontements entre équipes existantes

## Données

Les données proviennent de fichiers CSV (joueurs, équipes, compétitions) traités par le programme C pour optimiser les performances.
