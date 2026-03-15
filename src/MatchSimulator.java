import java.util.*;

class MatchSimulator {
    private Scanner inputScanner;
    
    public MatchSimulator(Scanner scanner) {
        this.inputScanner = scanner;
    }
    
    // Simuler un match avec noms d'équipes
    public void simulateMatch(List<Player> team1, List<Player> team2, String team1Name, String team2Name) {
        System.out.println("\n========================================");
        System.out.println("         MATCH EN COURS...");
        System.out.println("========================================");
        System.out.println(team1Name + " vs " + team2Name);
        
        // Calculer les forces des équipes
        double team1Attack = calculateTeamAttack(team1);
        double team1Defense = calculateTeamDefense(team1);
        double team2Attack = calculateTeamAttack(team2);
        double team2Defense = calculateTeamDefense(team2);
        
        // Simuler le match (90 minutes simulées en quelques événements)
        int team1Goals = 0;
        int team2Goals = 0;
        List<String> events = new ArrayList<>();
        
        Random rand = new Random();
        
        // Simuler des événements de match (buts, occasions, etc.)
        for (int minute = 0; minute < 90; minute += 5) {
            // Chance de but pour équipe 1
            double team1Chance = (team1Attack / (team1Attack + team2Defense)) * 0.15;
            if (rand.nextDouble() < team1Chance) {
                team1Goals++;
                Player scorer = team1.get(rand.nextInt(team1.size()));
                events.add(minute + "' - BUT! " + scorer.name + " marque pour " + team1Name + "! (" + team1Goals + "-" + team2Goals + ")");
            }
            
            // Chance de but pour équipe 2
            double team2Chance = (team2Attack / (team2Attack + team1Defense)) * 0.15;
            if (rand.nextDouble() < team2Chance) {
                team2Goals++;
                Player scorer = team2.get(rand.nextInt(team2.size()));
                events.add(minute + "' - BUT! " + scorer.name + " marque pour " + team2Name + "! (" + team1Goals + "-" + team2Goals + ")");
            }
        }
        
        // Afficher le résultat
        System.out.println("\n=== RESULTAT DU MATCH ===");
        System.out.println(team1Name + ": " + team1Goals);
        System.out.println(team2Name + ": " + team2Goals);
        
        if (team1Goals > team2Goals) {
            System.out.println("\n*** " + team1Name.toUpperCase() + " GAGNE! ***");
        } else if (team1Goals < team2Goals) {
            System.out.println("\n*** " + team2Name.toUpperCase() + " GAGNE! ***");
        } else {
            System.out.println("\n*** MATCH NUL ***");
        }
        
        // Afficher quelques événements clés
        if (!events.isEmpty()) {
            System.out.println("\n=== EVENEMENTS DU MATCH ===");
            int eventsToShow = Math.min(5, events.size());
            for (int i = 0; i < eventsToShow; i++) {
                System.out.println(events.get(i));
            }
            if (events.size() > 5) {
                System.out.println("... et " + (events.size() - 5) + " autres evenements");
            }
        }
        
        // Proposer une revanche
        System.out.println("\n1. Revanche");
        System.out.println("0. Retour");
        System.out.print("Choix: ");
        
        int choice = inputScanner.nextInt();
        if (choice == 1) {
            // Rejouer le match avec les mêmes équipes
            simulateMatch(team1, team2, team1Name, team2Name);
        }
    }
    
    // Calculer la force offensive d'une équipe
    private double calculateTeamAttack(List<Player> team) {
        double attack = 0.0;
        for (Player p : team) {
            // Basé sur les buts, passes décisives, xG, tirs, etc.
            attack += p.gls * 2.0;
            attack += p.ast * 1.5;
            attack += p.xG * 1.2;
            attack += p.sh * 0.1;
            attack += p.soT * 0.2;
            attack += p.sca * 0.15;
        }
        return attack / team.size(); // Moyenne par joueur
    }
    
    // Calculer la force défensive d'une équipe
    private double calculateTeamDefense(List<Player> team) {
        double defense = 0.0;
        for (Player p : team) {
            // Basé sur les tacles, interceptions, blocages, etc.
            defense += p.tkl * 1.0;
            defense += p.tklW * 1.5;
            defense += p.int_def * 1.2;
            defense += p.blocks * 1.0;
            defense += p.clr * 0.8;
            // Pénalité pour les cartons
            defense -= p.crdY * 0.5;
            defense -= p.crdR * 2.0;
        }
        return Math.max(0, defense / team.size()); // Moyenne par joueur, minimum 0
    }
}

