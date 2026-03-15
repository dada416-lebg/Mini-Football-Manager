import java.util.*;

class Team {
    String name;
    String comp;
    List<Player> players;
    
    Team(String name, String comp) {
        this.name = name;
        this.comp = comp;
        this.players = new ArrayList<>();
    }
}

