class Player {
    // Informations de base
    int id;
    int rk;
    String name;
    String nation;
    String position;
    String squad;
    String comp;
    double age;
    int born;
    // Statistiques principales
    int mp;              // Matches joués
    int starts;          // Titularisations
    int min;             // Minutes jouées
    int gls;             // Buts
    int ast;             // Passes décisives
    int g_plus_a;        // Buts + Passes
    // Statistiques avancées
    double xG;           // Expected Goals
    double xAG;          // Expected Assists
    double xG_plus_xAG;  // xG + xAG
    // Statistiques offensives
    int sh;              // Tirs
    int soT;             // Tirs cadrés
    double soT_pct;      // % Tirs cadrés
    double g_per_sh;     // Buts/Tir
    // Statistiques de passes
    int cmp;             // Passes réussies
    int att;             // Tentatives de passes
    double cmp_pct;      // % Passes réussies
    int ast_passing;     // Passes décisives (passing)
    // Statistiques défensives
    int tkl;             // Tacles
    int tklW;            // Tacles gagnés
    int int_def;         // Interceptions
    int blocks;          // Blocages
    int clr;             // Dégagements
    // Discipline
    int crdY;            // Cartons jaunes
    int crdR;            // Cartons rouges
    int fls;             // Fautes
    // Divers
    int sca;             // Actions créatrices de chances
    double sca90;        // Actions créatrices/90min
    
    // Score pour le classement (basé sur plusieurs stats)
    public double getScore() {
        return (gls * 3.0) + (ast * 2.0) + (xG * 1.5) + (xAG * 1.0) + 
               (tkl * 0.5) + (cmp_pct * 0.1) - (crdR * 2.0) - (crdY * 0.5);
    }
    
    public String toString() {
        return String.format("%s (%s) - %s - %.0f ans - %d buts, %d passes", 
                           name, position, nation, age, gls, ast);
    }
    
    public String getDetailedStats() {
        return String.format(
            "\n=== STATISTIQUES DE %s ===\n" +
            "Equipe: %s | Competition: %s\n" +
            "Position: %s | Nationalite: %s\n" +
            "Age: %.0f ans (ne en %d)\n" +
            "Matches: %d (%d titularisations) | Minutes: %d\n" +
            "BUTS: %d | Passes decisives: %d | Buts+Passes: %d\n" +
            "xG: %.2f | xAG: %.2f | xG+xAG: %.2f\n" +
            "Tirs: %d | Tirs cadres: %d (%.1f%%) | Buts/Tir: %.2f\n" +
            "Passes: %d/%d (%.1f%%) | Passes decisives: %d\n" +
            "Tacles: %d (%d gagnes) | Interceptions: %d | Blocages: %d | Degagements: %d\n" +
            "Cartons jaunes: %d | Cartons rouges: %d | Fautes: %d\n" +
            "Actions creatrices: %d (%.2f/90min)\n" +
            "Score total: %.2f\n",
            name.toUpperCase(), squad, comp, position, nation, age, born, 
            mp, starts, min, gls, ast, g_plus_a, xG, xAG, xG_plus_xAG,
            sh, soT, soT_pct, g_per_sh, cmp, att, cmp_pct, ast_passing,
            tkl, tklW, int_def, blocks, clr, crdY, crdR, fls, sca, sca90, getScore()
        );
    }
}

