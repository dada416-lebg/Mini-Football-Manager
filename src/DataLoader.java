import java.io.*;
import java.util.*;
import java.lang.ProcessBuilder;

class DataLoader {
    private Map<Integer, Player> allPlayers;
    private List<Competition> competitions;
    
    public DataLoader() {
        allPlayers = new HashMap<>();
        competitions = new ArrayList<>();
    }
    
    public Map<Integer, Player> getAllPlayers() {
        return allPlayers;
    }
    
    public List<Competition> getCompetitions() {
        return competitions;
    }
    
    // Vérifier et traiter le CSV si nécessaire
    public boolean processCSVIfNeeded() {
        File playersDataFile = new File("data/players_data.txt");
        File competitionsDataFile = new File("data/competitions_data.txt");
        File csvFile = new File("data/players_data_light-2024_2025.csv");
        
        // Si les fichiers structurés existent déjà, pas besoin de traiter
        if (playersDataFile.exists() && competitionsDataFile.exists()) {
            return true;
        }
        
        // Vérifier si le CSV existe
        if (!csvFile.exists()) {
            System.out.println("Erreur: Fichier CSV introuvable!");
            return false;
        }
        
        System.out.println("Traitement du fichier CSV en cours...");
        
        // Compiler le programme C si nécessaire
        File exeFile = new File("data/process_csv.exe");
        if (!exeFile.exists()) {
            System.out.println("Compilation du programme C...");
            if (!compileCProgram()) {
                System.out.println("Erreur: Impossible de compiler process_csv.c");
                return false;
            }
        }
        
        // Exécuter le programme C
        try {
            ProcessBuilder pb = new ProcessBuilder("data/process_csv.exe", "data/players_data_light-2024_2025.csv");
            pb.directory(new File(System.getProperty("user.dir")));
            Process process = pb.start();
            
            // Lire la sortie
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.out.println("Erreur lors du traitement du CSV (code: " + exitCode + ")");
                return false;
            }
            
            System.out.println("Traitement CSV termine avec succes!");
            return true;
        } catch (Exception e) {
            System.out.println("Erreur lors de l'execution de process_csv.exe: " + e.getMessage());
            return false;
        }
    }
    
    // Compiler le programme C
    private boolean compileCProgram() {
        try {
            ProcessBuilder pb = new ProcessBuilder("gcc", "src/c/process_csv.c", "-o", "data/process_csv.exe");
            pb.directory(new File(System.getProperty("user.dir")));
            Process process = pb.start();
            
            // Lire les erreurs
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            String errorLine;
            boolean hasError = false;
            while ((errorLine = errorReader.readLine()) != null) {
                System.out.println(errorLine);
                hasError = true;
            }
            
            int exitCode = process.waitFor();
            if (exitCode != 0 || hasError) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            System.out.println("Erreur lors de la compilation: " + e.getMessage());
            return false;
        }
    }
    
    // Charger tous les joueurs depuis le fichier structuré
    public void loadAllPlayers() {
        try {
            Scanner scanner = new Scanner(new File("data/players_data.txt"));
            int count = Integer.parseInt(scanner.nextLine().trim());
            
            for (int i = 0; i < count; i++) {
                String line = scanner.nextLine();
                String[] parts = line.split("\\|");
                
                if (parts.length >= 34) {
                    Player p = new Player();
                    int idx = 0;
                    
                    // Fonction utilitaire pour parser int qui peut être en double
                    java.util.function.Function<String, Integer> parseInt = (s) -> {
                        try {
                            return Integer.parseInt(s);
                        } catch (NumberFormatException e) {
                            return (int)Double.parseDouble(s);
                        }
                    };
                    
                    p.id = parseInt.apply(parts[idx++]);
                    p.rk = parseInt.apply(parts[idx++]);
                    p.name = parts[idx++];
                    p.nation = parts[idx++];
                    p.position = parts[idx++];
                    p.squad = parts[idx++];
                    p.comp = parts[idx++];
                    p.age = Double.parseDouble(parts[idx++]);
                    p.born = parseInt.apply(parts[idx++]);
                    // Statistiques principales
                    p.mp = parseInt.apply(parts[idx++]);
                    p.starts = parseInt.apply(parts[idx++]);
                    p.min = parseInt.apply(parts[idx++]);
                    p.gls = parseInt.apply(parts[idx++]);
                    p.ast = parseInt.apply(parts[idx++]);
                    p.g_plus_a = parseInt.apply(parts[idx++]);
                    // Statistiques avancées
                    p.xG = Double.parseDouble(parts[idx++]);
                    p.xAG = Double.parseDouble(parts[idx++]);
                    p.xG_plus_xAG = Double.parseDouble(parts[idx++]);
                    // Statistiques offensives
                    p.sh = parseInt.apply(parts[idx++]);
                    p.soT = parseInt.apply(parts[idx++]);
                    p.soT_pct = Double.parseDouble(parts[idx++]);
                    p.g_per_sh = Double.parseDouble(parts[idx++]);
                    // Statistiques de passes
                    p.cmp = parseInt.apply(parts[idx++]);
                    p.att = parseInt.apply(parts[idx++]);
                    p.cmp_pct = Double.parseDouble(parts[idx++]);
                    p.ast_passing = parseInt.apply(parts[idx++]);
                    // Statistiques défensives
                    p.tkl = parseInt.apply(parts[idx++]);
                    p.tklW = parseInt.apply(parts[idx++]);
                    p.int_def = parseInt.apply(parts[idx++]);
                    p.blocks = parseInt.apply(parts[idx++]);
                    p.clr = parseInt.apply(parts[idx++]);
                    // Discipline
                    p.crdY = parseInt.apply(parts[idx++]);
                    p.crdR = parseInt.apply(parts[idx++]);
                    p.fls = parseInt.apply(parts[idx++]);
                    // Divers - les 2 derniers champs (idx 33 et 34)
                    if (idx < parts.length) {
                        p.sca = parseInt.apply(parts[idx++]);
                    } else {
                        p.sca = 0;
                    }
                    if (idx < parts.length) {
                        p.sca90 = Double.parseDouble(parts[idx++]);
                    } else {
                        p.sca90 = 0.0;
                    }
                    
                    allPlayers.put(p.id, p);
                }
            }
            scanner.close();
            System.out.println("Chargement de " + allPlayers.size() + " joueurs");
            if (allPlayers.size() == 0) {
                System.err.println("ERREUR: Aucun joueur charge! Verifiez le format du fichier players_data.txt");
            } else {
                // Vérifier quelques IDs
                System.out.println("Exemple: Joueur ID 1 = " + (allPlayers.get(1) != null ? allPlayers.get(1).name : "NULL"));
                System.out.println("Exemple: Joueur ID 26 = " + (allPlayers.get(26) != null ? allPlayers.get(26).name : "NULL"));
            }
        } catch (Exception e) {
            System.out.println("Erreur lors du chargement des joueurs: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    // Charger les championnats et équipes depuis le fichier structuré
    public void loadCompetitions() {
        try {
            Scanner scanner = new Scanner(new File("data/competitions_data.txt"));
            int compCount = Integer.parseInt(scanner.nextLine().trim());
            
            for (int i = 0; i < compCount; i++) {
                String compLine = scanner.nextLine();
                String[] compParts = compLine.split("\\|");
                
                if (compParts.length >= 2) {
                    Competition comp = new Competition(compParts[0]);
                    int teamCount = Integer.parseInt(compParts[1]);
                    
                    for (int j = 0; j < teamCount; j++) {
                        String teamLine = scanner.nextLine();
                        // Enlever les espaces en début de ligne
                        teamLine = teamLine.trim();
                        if (teamLine.startsWith("  ")) {
                            teamLine = teamLine.substring(2).trim();
                        }
                        String[] teamParts = teamLine.split("\\|");
                        
                        if (teamParts.length >= 2) {
                            // Nettoyer le nom de l'équipe (enlever espaces)
                            String teamName = teamParts[0].trim();
                            Team team = new Team(teamName, comp.name);
                            int playerCount = Integer.parseInt(teamParts[1].trim());
                            
                            // Ajouter les joueurs à l'équipe
                            for (int k = 0; k < playerCount && (k + 2) < teamParts.length; k++) {
                                try {
                                    int playerId = Integer.parseInt(teamParts[k + 2].trim());
                                    Player p = allPlayers.get(playerId);
                                    if (p != null) {
                                        team.players.add(p);
                                    }
                                } catch (NumberFormatException e) {
                                    // Ignorer les IDs invalides
                                }
                            }
                            
                            comp.teams.add(team);
                        }
                    }
                    
                    competitions.add(comp);
                }
            }
            scanner.close();
            System.out.println("Chargement de " + competitions.size() + " championnats");
            
            // Vérifier une équipe
            if (competitions.size() > 0 && competitions.get(0).teams.size() > 0) {
                Team firstTeam = competitions.get(0).teams.get(0);
                System.out.println("Exemple equipe: " + firstTeam.name + " a " + firstTeam.players.size() + " joueurs");
            }
        } catch (Exception e) {
            System.out.println("Erreur lors du chargement des championnats: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    // Charger toutes les données
    public void loadAllData() {
        // Traiter le CSV si nécessaire
        if (!processCSVIfNeeded()) {
            System.out.println("Impossible de traiter le fichier CSV. Arret du programme.");
            System.exit(1);
        }
        
        // Charger d'abord tous les joueurs
        loadAllPlayers();
        
        // Ensuite charger les championnats et équipes
        loadCompetitions();
        
        int totalTeams = 0;
        for (Competition comp : competitions) {
            totalTeams += comp.teams.size();
        }
        System.out.println("Chargement termine: " + competitions.size() + " championnats, " + 
                         totalTeams + " equipes, " + allPlayers.size() + " joueurs");
    }
}

