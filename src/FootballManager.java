import java.util.*;

public class FootballManager {
    private List<Competition> competitions;
    private Map<Integer, Player> allPlayers;
    private List<Player> myTeam;
    private Scanner inputScanner;
    private DataLoader dataLoader;
    private MatchSimulator matchSimulator;
    
    public FootballManager() {
        competitions = new ArrayList<>();
        allPlayers = new HashMap<>();
        myTeam = new ArrayList<>();
        inputScanner = new Scanner(System.in);
        dataLoader = new DataLoader();
        matchSimulator = new MatchSimulator(inputScanner);
    }
    
    // Charger toutes les données
    public void loadAllData() {
        dataLoader.loadAllData();
        allPlayers = dataLoader.getAllPlayers();
        competitions = dataLoader.getCompetitions();
    }
    
    // Afficher le menu principal
    public void showMainMenu() {
        System.out.println("\n========================================");
        System.out.println("    MINI FOOTBALL MANAGER");
        System.out.println("========================================");
        System.out.println("1. Parcourir les championnats");
        System.out.println("2. Classement des joueurs");
        System.out.println("3. Voir mon equipe");
        System.out.println("4. Match entre equipes existantes");
        System.out.println("5. Quitter");
        System.out.print("Choix: ");
    }
    
    // Parcourir les championnats
    public void browseCompetitions() {
        while (true) {
            System.out.println("\n=== LISTE DES CHAMPIONNATS ===");
            for (int i = 0; i < competitions.size(); i++) {
                Competition comp = competitions.get(i);
                int totalPlayers = 0;
                for (Team t : comp.teams) {
                    totalPlayers += t.players.size();
                }
                System.out.println((i + 1) + ". " + comp.name + 
                                 " (" + comp.teams.size() + " equipes, " + totalPlayers + " joueurs)");
            }
            System.out.println("0. Retour au menu principal");
            System.out.print("Choisir un championnat (numero): ");
            
            int choice = inputScanner.nextInt();
            if (choice == 0) break;
            
            if (choice > 0 && choice <= competitions.size()) {
                browseTeamsInCompetition(choice - 1);
            } else {
                System.out.println("Choix invalide!");
            }
        }
    }
    
    // Parcourir les équipes d'un championnat
    public void browseTeamsInCompetition(int compIdx) {
        Competition comp = competitions.get(compIdx);
        
        while (true) {
            System.out.println("\n=== EQUIPES DE " + comp.name.toUpperCase() + " ===");
            for (int i = 0; i < comp.teams.size(); i++) {
                Team team = comp.teams.get(i);
                System.out.println((i + 1) + ". " + team.name + 
                                 " (" + team.players.size() + " joueurs)");
            }
            System.out.println("0. Retour");
            System.out.print("Choisir une equipe (numero): ");
            
            int choice = inputScanner.nextInt();
            if (choice == 0) break;
            
            if (choice > 0 && choice <= comp.teams.size()) {
                viewTeamPlayers(comp.teams.get(choice - 1));
            } else {
                System.out.println("Choix invalide!");
            }
        }
    }
    
    // Classement des joueurs selon leurs stats
    public void showRanking() {
        List<Player> sortedPlayers = new ArrayList<>(allPlayers.values());
        sortedPlayers.sort((p1, p2) -> Double.compare(p2.getScore(), p1.getScore()));
        String currentSort = "Score";
        
        while (true) {
            System.out.println("\n=== CLASSEMENT DES JOUEURS ===");
            System.out.println("Tri actuel: " + currentSort);
            System.out.printf("%-5s | %-30s | %-25s | %6s | %5s | %6s\n", 
                "Rang", "Nom", "Equipe", "Matchs", "Buts", "Passes");
            System.out.println("------|--------------------------------|---------------------------|--------|-------|--------");
            
            int displayCount = Math.min(50, sortedPlayers.size());
            for (int i = 0; i < displayCount; i++) {
                Player p = sortedPlayers.get(i);
                // Tronquer les noms et équipes trop longs
                String name = p.name.length() > 30 ? p.name.substring(0, 27) + "..." : p.name;
                String squad = p.squad.length() > 25 ? p.squad.substring(0, 22) + "..." : p.squad;
                System.out.printf("%-5d | %-30s | %-25s | %6d | %5d | %6d\n",
                    i + 1, name, squad, p.mp, p.gls, p.ast);
            }
            
            System.out.println("\n1. Voir statistiques d'un joueur");
            System.out.println("2. Filtrer par position");
            System.out.println("3. Trier par nombre de buts");
            System.out.println("4. Trier par nombre de passes decisives");
            System.out.println("0. Retour");
            System.out.print("Choix: ");
            
            int choice = inputScanner.nextInt();
            if (choice == 0) break;
            
            if (choice == 1) {
                System.out.print("Rang du joueur (1-" + displayCount + "): ");
                int rank = inputScanner.nextInt();
                if (rank > 0 && rank <= displayCount) {
                    viewPlayerStats(sortedPlayers.get(rank - 1));
                }
            } else if (choice == 2) {
                System.out.print("Position (DF/MF/FW/GK): ");
                String pos = inputScanner.next();
                showRankingByPosition(sortedPlayers, pos);
            } else if (choice == 3) {
                // Trier par buts (décroissant), puis par matchs joués (croissant) en cas d'égalité
                sortedPlayers.sort((p1, p2) -> {
                    int butsCompare = Integer.compare(p2.gls, p1.gls);
                    if (butsCompare != 0) return butsCompare;
                    // En cas d'égalité de buts, celui qui a joué moins de matchs est mieux classé
                    return Integer.compare(p1.mp, p2.mp);
                });
                currentSort = "Buts";
            } else if (choice == 4) {
                // Trier par passes décisives (décroissant), puis par matchs joués (croissant) en cas d'égalité
                sortedPlayers.sort((p1, p2) -> {
                    int passesCompare = Integer.compare(p2.ast, p1.ast);
                    if (passesCompare != 0) return passesCompare;
                    // En cas d'égalité de passes, celui qui a joué moins de matchs est mieux classé
                    return Integer.compare(p1.mp, p2.mp);
                });
                currentSort = "Passes decisives";
            }
        }
    }
    
    // Classement par position
    private void showRankingByPosition(List<Player> sortedPlayers, String position) {
        List<Player> filtered = new ArrayList<>();
        for (Player p : sortedPlayers) {
            if (p.position.contains(position)) {
                filtered.add(p);
            }
        }
        
        System.out.println("\n=== CLASSEMENT " + position + " ===");
        System.out.printf("%-5s | %-30s | %-25s | %6s | %5s | %6s\n", 
            "Rang", "Nom", "Equipe", "Matchs", "Buts", "Passes");
        System.out.println("------|--------------------------------|---------------------------|--------|-------|--------");
        
        int displayCount = Math.min(30, filtered.size());
        for (int i = 0; i < displayCount; i++) {
            Player p = filtered.get(i);
            // Tronquer les noms et équipes trop longs
            String name = p.name.length() > 30 ? p.name.substring(0, 27) + "..." : p.name;
            String squad = p.squad.length() > 25 ? p.squad.substring(0, 22) + "..." : p.squad;
            System.out.printf("%-5d | %-30s | %-25s | %6d | %5d | %6d\n",
                i + 1, name, squad, p.mp, p.gls, p.ast);
        }
        System.out.println("\nAppuyez sur Entree pour continuer...");
        inputScanner.nextLine();
        inputScanner.nextLine();
    }
    
    // Voir les joueurs d'une équipe
    public void viewTeamPlayers(Team team) {
        while (true) {
            System.out.println("\n=== JOUEURS DE " + team.name.toUpperCase() + " ===");
            System.out.println("Votre equipe: " + myTeam.size() + "/11 joueurs");
            System.out.println();
            for (int i = 0; i < team.players.size(); i++) {
                Player p = team.players.get(i);
                System.out.println((i + 1) + ". " + p.toString());
            }
            System.out.println("0. Retour");
            System.out.print("Choisir un joueur (numero) ou 'a' pour ajouter a mon equipe: ");
            
            String input = inputScanner.next();
            if (input.equals("0")) break;
            
            if (input.equals("a")) {
                System.out.print("Numero du joueur a ajouter: ");
                int playerNum = inputScanner.nextInt();
                if (playerNum > 0 && playerNum <= team.players.size()) {
                    addToMyTeam(team.players.get(playerNum - 1));
                }
            } else {
                try {
                    int playerNum = Integer.parseInt(input);
                    if (playerNum > 0 && playerNum <= team.players.size()) {
                        viewPlayerStats(team.players.get(playerNum - 1));
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Choix invalide!");
                }
            }
        }
    }
    
    // Voir les statistiques d'un joueur
    public void viewPlayerStats(Player player) {
        System.out.println(player.getDetailedStats());
        System.out.println("1. Ajouter a mon equipe");
        System.out.println("0. Retour");
        System.out.print("Choix: ");
        
        int choice = inputScanner.nextInt();
        if (choice == 1) {
            addToMyTeam(player);
        }
    }
    
    // Ajouter un joueur à mon équipe
    public void addToMyTeam(Player player) {
        if (myTeam.size() >= 11) {
            System.out.println("Votre equipe est complete (11 joueurs maximum)!");
            return;
        }
        
        // Vérifier si le joueur n'est pas déjà dans l'équipe
        for (Player p : myTeam) {
            if (p.id == player.id) {
                System.out.println("Ce joueur est deja dans votre equipe!");
                return;
            }
        }
        
        myTeam.add(player);
        System.out.println(player.name + " ajoute a votre equipe!");
        System.out.println("Votre equipe contient maintenant " + myTeam.size() + " joueur(s)");
    }
    
    // Voir mon équipe
    public void viewMyTeam() {
        while (true) {
            System.out.println("\n=== MON EQUIPE ===");
            if (myTeam.isEmpty()) {
                System.out.println("Votre equipe est vide.");
                System.out.println("\n1. Selectionner une equipe existante");
                System.out.println("0. Retour");
                System.out.print("Choix: ");
                
                int choice = inputScanner.nextInt();
                if (choice == 0) break;
                
                if (choice == 1) {
                    selectExistingTeam();
                }
            } else {
                System.out.println("Nombre de joueurs: " + myTeam.size() + "/11\n");
                for (int i = 0; i < myTeam.size(); i++) {
                    Player p = myTeam.get(i);
                    System.out.println((i + 1) + ". " + p.toString());
                }
                
                System.out.println("\n1. Voir statistiques d'un joueur");
                System.out.println("2. Retirer un joueur");
                if (myTeam.size() == 11) {
                    System.out.println("3. Jouer un match");
                } else {
                    System.out.println("3. Jouer un match (besoin de 11 joueurs)");
                }
                System.out.println("0. Retour");
                System.out.print("Choix: ");
                
                int choice = inputScanner.nextInt();
                if (choice == 0) break;
                
                if (choice == 1) {
                    System.out.print("Numero du joueur: ");
                    int playerNum = inputScanner.nextInt();
                    if (playerNum > 0 && playerNum <= myTeam.size()) {
                        viewPlayerStats(myTeam.get(playerNum - 1));
                    }
                } else if (choice == 2) {
                    System.out.print("Numero du joueur a retirer: ");
                    int playerNum = inputScanner.nextInt();
                    if (playerNum > 0 && playerNum <= myTeam.size()) {
                        Player removed = myTeam.remove(playerNum - 1);
                        System.out.println(removed.name + " retire de votre equipe");
                    }
                } else if (choice == 3) {
                    if (myTeam.size() == 11) {
                        playMatch();
                    } else {
                        System.out.println("Vous devez avoir exactement 11 joueurs pour jouer un match!");
                    }
                }
            }
        }
    }
    
    // Sélectionner une équipe existante et l'ajouter à mon équipe
    public void selectExistingTeam() {
        while (true) {
            System.out.println("\n=== SELECTION D'UNE EQUIPE EXISTANTE ===");
            System.out.println("Choisissez un championnat:");
            
            for (int i = 0; i < competitions.size(); i++) {
                Competition comp = competitions.get(i);
                int totalPlayers = 0;
                for (Team t : comp.teams) {
                    totalPlayers += t.players.size();
                }
                System.out.println((i + 1) + ". " + comp.name + 
                                 " (" + comp.teams.size() + " equipes, " + totalPlayers + " joueurs)");
            }
            System.out.println("0. Annuler");
            System.out.print("Choisir un championnat (numero): ");
            
            int compChoice = inputScanner.nextInt();
            if (compChoice == 0) break;
            
            if (compChoice > 0 && compChoice <= competitions.size()) {
                Competition comp = competitions.get(compChoice - 1);
                
                System.out.println("\n=== EQUIPES DE " + comp.name.toUpperCase() + " ===");
                for (int i = 0; i < comp.teams.size(); i++) {
                    Team team = comp.teams.get(i);
                    System.out.println((i + 1) + ". " + team.name + 
                                     " (" + team.players.size() + " joueurs)");
                }
                System.out.println("0. Retour");
                System.out.print("Choisir une equipe (numero): ");
                
                int teamChoice = inputScanner.nextInt();
                if (teamChoice == 0) continue;
                
                if (teamChoice > 0 && teamChoice <= comp.teams.size()) {
                    Team selectedTeam = comp.teams.get(teamChoice - 1);
                    
                    // Vider l'équipe actuelle et ajouter tous les joueurs de l'équipe sélectionnée
                    myTeam.clear();
                    int added = 0;
                    int maxToAdd = Math.min(11, selectedTeam.players.size());
                    
                    for (int i = 0; i < maxToAdd; i++) {
                        myTeam.add(selectedTeam.players.get(i));
                        added++;
                    }
                    
                    System.out.println("\n" + added + " joueur(s) de " + selectedTeam.name + " ajoute(s) a votre equipe!");
                    if (selectedTeam.players.size() > 11) {
                        System.out.println("Note: Seulement les 11 premiers joueurs ont ete ajoutes.");
                    }
                    System.out.println("Votre equipe contient maintenant " + myTeam.size() + " joueur(s)");
                    break;
                } else {
                    System.out.println("Choix invalide!");
                }
            } else {
                System.out.println("Choix invalide!");
            }
        }
    }
    
    // Jouer un match entre deux équipes existantes
    public void playMatchBetweenTeams() {
        System.out.println("\n=== MATCH ENTRE EQUIPES EXISTANTES ===");
        
        // Sélectionner la première équipe
        Team team1 = selectTeamForMatch("premiere");
        if (team1 == null) return;
        
        // Sélectionner la deuxième équipe
        Team team2 = selectTeamForMatch("seconde");
        if (team2 == null) return;
        
        if (team1.name.equals(team2.name)) {
            System.out.println("Vous ne pouvez pas faire jouer une equipe contre elle-meme!");
            return;
        }
        
        // Sélectionner 11 joueurs pour chaque équipe
        List<Player> team1Players = selectPlayersForMatch(team1, "Equipe 1: " + team1.name);
        if (team1Players == null || team1Players.size() != 11) return;
        
        List<Player> team2Players = selectPlayersForMatch(team2, "Equipe 2: " + team2.name);
        if (team2Players == null || team2Players.size() != 11) return;
        
        // Jouer le match
        matchSimulator.simulateMatch(team1Players, team2Players, team1.name, team2.name);
    }
    
    // Sélectionner une équipe pour un match (avec navigation championnat -> équipe)
    private Team selectTeamForMatch(String ordre) {
        while (true) {
            System.out.println("\n=== SELECTION DE LA " + ordre.toUpperCase() + " EQUIPE ===");
            System.out.println("Choisissez un championnat:");
            
            for (int i = 0; i < competitions.size(); i++) {
                Competition comp = competitions.get(i);
                int teamsWith11Plus = 0;
                for (Team t : comp.teams) {
                    if (t.players.size() >= 11) teamsWith11Plus++;
                }
                System.out.println((i + 1) + ". " + comp.name + 
                                 " (" + teamsWith11Plus + " equipes avec 11+ joueurs)");
            }
            System.out.println("0. Annuler");
            System.out.print("Choisir un championnat (numero): ");
            
            int compChoice = inputScanner.nextInt();
            if (compChoice == 0) return null;
            
            if (compChoice > 0 && compChoice <= competitions.size()) {
                Competition comp = competitions.get(compChoice - 1);
                
                System.out.println("\n=== EQUIPES DE " + comp.name.toUpperCase() + " (11+ joueurs) ===");
                List<Team> validTeams = new ArrayList<>();
                for (Team team : comp.teams) {
                    if (team.players.size() >= 11) {
                        validTeams.add(team);
                    }
                }
                
                if (validTeams.isEmpty()) {
                    System.out.println("Aucune equipe avec 11+ joueurs dans ce championnat!");
                    continue;
                }
                
                for (int i = 0; i < validTeams.size(); i++) {
                    Team team = validTeams.get(i);
                    System.out.println((i + 1) + ". " + team.name + 
                                     " (" + team.players.size() + " joueurs)");
                }
                System.out.println("0. Retour");
                System.out.print("Choisir une equipe (numero): ");
                
                int teamChoice = inputScanner.nextInt();
                if (teamChoice == 0) continue;
                
                if (teamChoice > 0 && teamChoice <= validTeams.size()) {
                    return validTeams.get(teamChoice - 1);
                } else {
                    System.out.println("Choix invalide!");
                }
            } else {
                System.out.println("Choix invalide!");
            }
        }
    }
    
    // Sélectionner 11 joueurs parmi une équipe
    private List<Player> selectPlayersForMatch(Team team, String teamName) {
        System.out.println("\n=== SELECTION DES 11 JOUEURS POUR " + teamName.toUpperCase() + " ===");
        System.out.println("Selectionnez 11 joueurs parmi " + team.players.size() + " disponibles:");
        
        List<Player> selected = new ArrayList<>();
        boolean[] selectedIndices = new boolean[team.players.size()];
        
        while (selected.size() < 11) {
            System.out.println("\nJoueurs disponibles:");
            for (int i = 0; i < team.players.size(); i++) {
                Player p = team.players.get(i);
                String marker = selectedIndices[i] ? "[SELECTIONNE] " : "";
                System.out.println((i + 1) + ". " + marker + p.toString());
            }
            System.out.println("\nJoueurs selectionnes: " + selected.size() + "/11");
            System.out.print("Choisir un joueur (numero) ou 'f' pour finir avec les meilleurs: ");
            
            String input = inputScanner.next();
            if (input.equals("f") || input.equals("F")) {
                // Sélectionner automatiquement les 11 meilleurs joueurs restants
                List<Player> remaining = new ArrayList<>();
                for (int i = 0; i < team.players.size(); i++) {
                    if (!selectedIndices[i]) {
                        remaining.add(team.players.get(i));
                    }
                }
                remaining.sort((p1, p2) -> Double.compare(p2.getScore(), p1.getScore()));
                int needed = 11 - selected.size();
                for (int i = 0; i < needed && i < remaining.size(); i++) {
                    selected.add(remaining.get(i));
                }
                break;
            }
            
            try {
                int playerNum = Integer.parseInt(input);
                if (playerNum > 0 && playerNum <= team.players.size()) {
                    int idx = playerNum - 1;
                    if (selectedIndices[idx]) {
                        System.out.println("Ce joueur est deja selectionne!");
                    } else {
                        selected.add(team.players.get(idx));
                        selectedIndices[idx] = true;
                        System.out.println(team.players.get(idx).name + " ajoute a la selection!");
                    }
                } else {
                    System.out.println("Numero invalide!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Choix invalide!");
            }
        }
        
        if (selected.size() < 11) {
            System.out.println("Vous devez selectionner exactement 11 joueurs!");
            return null;
        }
        
        System.out.println("\n11 joueurs selectionnes pour " + teamName);
        return selected;
    }
    
    // Jouer un match
    public void playMatch() {
        System.out.println("\n=== SELECTION DE L'EQUIPE ADVERSE ===");
        
        // Afficher toutes les équipes disponibles
        List<Team> allTeams = new ArrayList<>();
        for (Competition comp : competitions) {
            for (Team team : comp.teams) {
                if (team.players.size() >= 11) { // Seulement les équipes avec au moins 11 joueurs
                    allTeams.add(team);
                }
            }
        }
        
        if (allTeams.isEmpty()) {
            System.out.println("Aucune equipe adverse disponible avec 11 joueurs minimum!");
            return;
        }
        
        // Afficher les équipes
        for (int i = 0; i < allTeams.size(); i++) {
            Team t = allTeams.get(i);
            System.out.println((i + 1) + ". " + t.name + " (" + t.comp + ") - " + t.players.size() + " joueurs");
        }
        System.out.println("0. Annuler");
        System.out.print("Choisir une equipe adverse: ");
        
        int choice = inputScanner.nextInt();
        if (choice == 0 || choice < 1 || choice > allTeams.size()) {
            return;
        }
        
        Team opponentTeam = allTeams.get(choice - 1);
        
        // Sélectionner 11 joueurs de l'équipe adverse
        List<Player> opponentPlayers = selectPlayersForMatch(opponentTeam, "Equipe adverse: " + opponentTeam.name);
        if (opponentPlayers == null || opponentPlayers.size() != 11) {
            System.out.println("Selection annulee.");
            return;
        }
        
        // Jouer le match
        matchSimulator.simulateMatch(myTeam, opponentPlayers, "Votre equipe", opponentTeam.name);
    }
    
    // Lancer l'application
    public void run() {
        System.out.println("Chargement des donnees...");
        loadAllData();
        
        while (true) {
            showMainMenu();
            int choice = inputScanner.nextInt();
            
            switch (choice) {
                case 1:
                    browseCompetitions();
                    break;
                case 2:
                    showRanking();
                    break;
                case 3:
                    viewMyTeam();
                    break;
                case 4:
                    playMatchBetweenTeams();
                    break;
                case 5:
                    System.out.println("Au revoir!");
                    inputScanner.close();
                    return;
                default:
                    System.out.println("Choix invalide!");
            }
        }
    }
    
    public static void main(String[] args) {
        FootballManager manager = new FootballManager();
        manager.run();
    }
}
