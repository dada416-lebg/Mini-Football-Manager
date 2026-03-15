#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <ctype.h>

#define MAX_LINE 10000
#define MAX_FIELDS 200
#define MAX_NAME 200
#define MAX_TEAM 100
#define MAX_COMP 100
#define MAX_PLAYERS 10000
#define MAX_TEAMS 200  
#define MAX_COMPETITIONS 50
#define MAX_PLAYERS_PER_TEAM 100  
// Structure joueur
typedef struct {
    int id;
    int rk;
    char name[MAX_NAME];
    char nation[50];
    char position[50];
    char squad[MAX_TEAM];
    char comp[MAX_COMP];
    double age;
    int born;
    // Statistiques principales
    int mp;              // Matches joués
    int starts;          // Titularisations
    int min;             // Minutes jouées
    int gls;             // Buts
    int ast;             // Passes décisives
    int g_plus_a;        // Buts + Passes
    
    double xG;            // Expected Goals
    double xAG;           // Expected Assists
    double xG_plus_xAG;   // xG + xAG
   
    int sh;               // Tirs
    int soT;              // Tirs cadrés
    double soT_pct;       // % Tirs cadrés
    double g_per_sh;      // Buts/Tir
   
    int cmp;              // Passes réussies
    int att;              // Tentatives de passes
    double cmp_pct;       // % Passes réussies
    int ast_passing;     // Passes décisives (passing)
    
    int tkl;              // Tacles
    int tklW;             // Tacles gagnés
    int int_def;          // Interceptions
    int blocks;           // Blocages
    int clr;              // Dégagements
   
    int crdY;             // Cartons jaunes
    int crdR;             // Cartons rouges
    int fls;              // Fautes
  
    int sca;              // Actions créatrices de chances
    double sca90;         // Actions créatrices/90min
} Player;

// Structure équipe avec tableau ID de joueurs 
typedef struct {
    char name[MAX_TEAM];
    char comp[MAX_COMP];
    int player_count;
    int player_ids[MAX_PLAYERS_PER_TEAM];  // IDs des joueurs au lieu des structures complètes
} Team;

// Structure championnat avec tableau d'équipes
typedef struct {
    char name[MAX_COMP];
    int team_count;
    Team teams[MAX_TEAMS]; 
} Competition;

Player all_players[MAX_PLAYERS];
Competition competitions[MAX_COMPETITIONS];
int player_count = 0;
int competition_count = 0;

// Fonction pour nettoyer une chaîne
void clean_string(char *str) {
    int i, j = 0;
    for (i = 0; str[i]; i++) {
        if (str[i] != '"' && str[i] != '\n' && str[i] != '\r') {
            str[j++] = str[i];
        }
    }
    str[j] = '\0';
    while (j > 0 && isspace(str[j-1])) {
        str[--j] = '\0';
    }
}

// Trouver ou créer un championnat
int find_or_create_competition(const char *comp_name) {
    int i;
    for (i = 0; i < competition_count; i++) {
        if (strcmp(competitions[i].name, comp_name) == 0) {
            return i;
        }
    }
    strcpy(competitions[competition_count].name, comp_name);
    competitions[competition_count].team_count = 0;
    return competition_count++;
}

// Trouver ou créer une équipe dans un championnat
int find_or_create_team_in_comp(int comp_idx, const char *team_name) {
    Competition *comp = &competitions[comp_idx];
    int i;
    for (i = 0; i < comp->team_count; i++) {
        if (strcmp(comp->teams[i].name, team_name) == 0) {
            return i;
        }
    }
    // Créer nouvelle équipe
    strcpy(comp->teams[comp->team_count].name, team_name);
    strcpy(comp->teams[comp->team_count].comp, comp->name);
    comp->teams[comp->team_count].player_count = 0;
    return comp->team_count++;
}

// Parser une valeur numérique
int parse_int(const char *str) {
    if (!str || strlen(str) == 0) return 0;
    double d = atof(str);
    return (int)d;
}

double parse_double(const char *str) {
    if (!str || strlen(str) == 0) return 0.0;
    return atof(str);
}

// Parser une ligne CSV
int parse_csv_line(char *line, char *fields[], int max_fields) {
    int field_count = 0;
    int in_quotes = 0;
    char *start = line;
    char *current = line;
    
    while (*current && field_count < max_fields) {
        if (*current == '"') {
            in_quotes = !in_quotes;
        } else if (*current == ',' && !in_quotes) {
            *current = '\0';
            fields[field_count++] = start;
            start = current + 1;
        }
        current++;
    }
    
    if (field_count < max_fields) {
        fields[field_count++] = start;
    }
    
    return field_count;
}

// Initialiser un joueur avec toutes les valeurs par défaut
void init_player(Player *p) {
    memset(p, 0, sizeof(Player));
}

// Lire le CSV et créer les structures
void process_csv(const char *filename) {
    FILE *file = fopen(filename, "r");
    if (!file) {
        printf("Erreur: Impossible d'ouvrir le fichier %s\n", filename);
        exit(1);
    }

    char line[MAX_LINE];
    char *fields[MAX_FIELDS];
    int line_num = 0;

    // Lire l'en-tête
    if (!fgets(line, MAX_LINE, file)) {
        fclose(file);
        return;
    }
    line_num++;

    // Lire les données
    while (fgets(line, MAX_LINE, file) && player_count < MAX_PLAYERS) {
        line_num++;
        
        int len = strlen(line);
        if (len > 0 && line[len-1] == '\n') {
            line[len-1] = '\0';
        }
        
        int field_count = parse_csv_line(line, fields, MAX_FIELDS);
        if (field_count < 10) continue;

        Player *p = &all_players[player_count];
        init_player(p);
        p->id = player_count + 1;

        // Parser uniquement les champs les plus importants
        if (field_count > 0) p->rk = parse_int(fields[0]);
        if (field_count > 1) { strncpy(p->name, fields[1], MAX_NAME-1); clean_string(p->name); }
        if (field_count > 2) { strncpy(p->nation, fields[2], 49); clean_string(p->nation); }
        if (field_count > 3) { strncpy(p->position, fields[3], 49); clean_string(p->position); }
        if (field_count > 4) { strncpy(p->squad, fields[4], MAX_TEAM-1); clean_string(p->squad); }
        if (field_count > 5) { strncpy(p->comp, fields[5], MAX_COMP-1); clean_string(p->comp); }
        if (field_count > 6) p->age = parse_double(fields[6]);
        if (field_count > 7) p->born = parse_int(fields[7]);
        // Statistiques principales
        if (field_count > 8) p->mp = parse_int(fields[8]);
        if (field_count > 9) p->starts = parse_int(fields[9]);
        if (field_count > 10) p->min = parse_int(fields[10]);
        if (field_count > 12) p->gls = parse_int(fields[12]);
        if (field_count > 13) p->ast = parse_int(fields[13]);
        if (field_count > 14) p->g_plus_a = parse_int(fields[14]);
        // Statistiques avancées
        if (field_count > 20) p->xG = parse_double(fields[20]);
        if (field_count > 22) p->xAG = parse_double(fields[22]);
        if (field_count > 25) p->xG_plus_xAG = parse_double(fields[25]);
        // Statistiques offensives
        if (field_count > 29) p->sh = parse_int(fields[29]);
        if (field_count > 30) p->soT = parse_int(fields[30]);
        if (field_count > 31) p->soT_pct = parse_double(fields[31]);
        if (field_count > 34) p->g_per_sh = parse_double(fields[34]);
        // Statistiques de passes
        if (field_count > 39) p->cmp = parse_int(fields[39]);
        if (field_count > 40) p->att = parse_int(fields[40]);
        if (field_count > 41) p->cmp_pct = parse_double(fields[41]);
        if (field_count > 44) p->ast_passing = parse_int(fields[44]);
        // Statistiques défensives
        if (field_count > 63) p->tkl = parse_int(fields[63]);
        if (field_count > 64) p->tklW = parse_int(fields[64]);
        if (field_count > 73) p->int_def = parse_int(fields[73]);
        if (field_count > 70) p->blocks = parse_int(fields[70]);
        if (field_count > 75) p->clr = parse_int(fields[75]);
        // Discipline
        if (field_count > 18) p->crdY = parse_int(fields[18]);
        if (field_count > 19) p->crdR = parse_int(fields[19]);
        if (field_count > 120) p->fls = parse_int(fields[120]);
        // Divers
        if (field_count > 90) p->sca = parse_int(fields[90]);
        if (field_count > 91) p->sca90 = parse_double(fields[91]);

        // Ajouter le joueur à son équipe dans son championnat
        if (strlen(p->comp) > 0 && strlen(p->squad) > 0) {
            int comp_idx = find_or_create_competition(p->comp);
            int team_idx = find_or_create_team_in_comp(comp_idx, p->squad);
            Competition *comp = &competitions[comp_idx];
            Team *team = &comp->teams[team_idx];
            
            // Stocker seulement l'ID du joueur (plus léger)
            if (team->player_count < MAX_PLAYERS_PER_TEAM) {
                team->player_ids[team->player_count] = p->id;
                team->player_count++;
            }
        }

        player_count++;
    }

    fclose(file);
    
    // Compter le total d'équipes
    int total_teams = 0;
    for (int i = 0; i < competition_count; i++) {
        total_teams += competitions[i].team_count;
    }
    
    printf("Traite %d joueurs dans %d equipes repartis dans %d championnats\n", 
           player_count, total_teams, competition_count);
}

// Écrire toutes les données structurées
void write_all_data() {
    // Écrire tous les joueurs avec tous leurs attributs
    FILE *file = fopen("data/players_data.txt", "w");
    if (!file) {
        printf("Erreur: Impossible de creer players_data.txt\n");
        return;
    }
    
    fprintf(file, "%d\n", player_count);
    for (int i = 0; i < player_count; i++) {
        Player *p = &all_players[i];
        // Format simplifié avec seulement les stats importantes
        fprintf(file, "%d|%d|%s|%s|%s|%s|%s|%.1f|%d|%d|%d|%d|%d|%d|%d|%.2f|%.2f|%.2f|%d|%d|%.2f|%.2f|%d|%d|%d|%d|%d|%d|%d|%d|%d|%d|%d|%.2f\n",
                p->id, p->rk, p->name, p->nation, p->position, p->squad, p->comp,
                p->age, p->born, p->mp, p->starts, p->min,
                p->gls, p->ast, p->g_plus_a,
                p->xG, p->xAG, p->xG_plus_xAG,
                p->sh, p->soT, p->soT_pct, p->g_per_sh,
                p->cmp, p->att, p->cmp_pct, p->ast_passing,
                p->tkl, p->tklW, p->int_def, p->blocks, p->clr,
                p->crdY, p->crdR, p->fls,
                p->sca, p->sca90);
    }
    fclose(file);
    
    // Écrire les championnats avec leurs équipes
    FILE *comp_file = fopen("data/competitions_data.txt", "w");
    if (!comp_file) {
        printf("Erreur: Impossible de creer competitions_data.txt\n");
        return;
    }
    
    fprintf(comp_file, "%d\n", competition_count);
    for (int i = 0; i < competition_count; i++) {
        Competition *comp = &competitions[i];
        fprintf(comp_file, "%s|%d\n", comp->name, comp->team_count);
        
        for (int j = 0; j < comp->team_count; j++) {
            Team *team = &comp->teams[j];
            fprintf(comp_file, "  %s|%d", team->name, team->player_count);
            for (int k = 0; k < team->player_count; k++) {
                fprintf(comp_file, "|%d", team->player_ids[k]);
            }
            fprintf(comp_file, "\n");
        }
    }
    fclose(comp_file);
    
    printf("Donnees structurees creees avec succes!\n");
}

int main(int argc, char *argv[]) {
    const char *csv_file = "players_data_light-2024_2025.csv";
    
    if (argc > 1) {
        csv_file = argv[1];
    }

    printf("Traitement du fichier CSV: %s\n", csv_file);
    process_csv(csv_file);
    write_all_data();
    
    return 0;
}
