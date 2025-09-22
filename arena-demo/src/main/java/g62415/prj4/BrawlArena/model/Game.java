package g62415.prj4.BrawlArena.model;

import g62415.prj4.BrawlArena.dto.MatchDto;
import g62415.prj4.BrawlArena.util.DatabaseService;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDateTime;

/**
 * The Game class manages a complete match between two teams.
 * It handles battle simulation, database persistence, and property change notifications.
 */
public class Game {

    /** First team participating in the match */
    private Team team1;

    /** Second team participating in the match */
    private Team team2;

    /** Object responsible for simulating the battle logic */
    private BattleSimulator battleSimulator;

    /** Database service for saving brawlers, teams, and matches */
    private DatabaseService dbService;

    /** Indicates whether the battle is over */
    private boolean isOver;

    /** Winning team (null if undecided) */
    private Team winner;

    /** Date and time of the match */
    private LocalDateTime date;

    /** Unique ID of the match */
    private int id;

    /** PropertyChangeSupport to notify listeners of updates (e.g. game over, health changes) */
    private final PropertyChangeSupport pcs;

    /** Constructor - initializes the database service and the listener system */
    public Game() {
        this.dbService = new DatabaseService();
        this.pcs = new PropertyChangeSupport(this);
    }

    /**
     * Creates a new match between two teams with their respective brawlers.
     * Saves the teams and brawlers to the database.
     */
    public void createMatch(String team1Name, String team2Name, Brawler b1, Brawler b2, Brawler b3, Brawler b4) {
        this.date = LocalDateTime.now();

        int b1Id = dbService.saveBrawler(b1);
        int b2Id = dbService.saveBrawler(b2);
        int b3Id = dbService.saveBrawler(b3);
        int b4Id = dbService.saveBrawler(b4);

        this.team1 = new Team(0, team1Name, b1, b2);
        this.team2 = new Team(0, team2Name, b3, b4);

        int team1Id = dbService.saveTeam(team1);
        int team2Id = dbService.saveTeam(team2);
        this.team1.setId(team1Id);
        this.team2.setId(team2Id);

        this.battleSimulator = new BattleSimulator(team1, team2);
        this.isOver = false;
        this.winner = null;
    }

    /** Chooses randomly which team will start the battle */
    public void determineFirstTeam() {
        battleSimulator.choiceTeam(team1, team2);
    }

    /**
     * Executes an attack from one brawler to another and checks the battle status.
     */
    public void executeAttack(Brawler attacker, Brawler defender, int guess) {
        int oldHealth = defender.getHealth();
        battleSimulator.attack(attacker, defender, guess);
        pcs.firePropertyChange("brawlerHealthChanged", null, defender);
        checkBattleStatus();
    }

    /**
     * Executes a defense action for a brawler and checks the battle status.
     */
    public void executeDefense(Brawler defender, int guess) {
        int oldHealth = defender.getHealth();
        battleSimulator.defense(defender, guess);
        pcs.firePropertyChange("brawlerHealthChanged", null, defender);
        checkBattleStatus();
    }

    /** Switches active brawler for team 1 */
    public void executeChangeBrawlerT1() {
        battleSimulator.changeBrawlerFirstTeam();
    }

    /** Switches active brawler for team 2 */
    public void executeChangeBrawlerT2() {
        battleSimulator.changeBrawlerSecondTeam();
    }

    /**
     * Checks if the battle is over, sets the winner, and triggers saving the match to the database.
     */
    private void checkBattleStatus() {
        if (battleSimulator.isBattleOver()) {
            Team oldWinner = this.winner;
            winner = battleSimulator.getWinner();
            isOver = true;
            saveMatch();

            pcs.firePropertyChange("gameOver", false, true);
            pcs.firePropertyChange("winner", oldWinner, winner);
        }
    }

    /**
     * @return true if the match is over.
     */
    public boolean isBattleOver() {
        return isOver;
    }

    /**
     * Saves the match result and statistics to the database.
     */
    public void saveMatch() {
        try {
            int scoreTeam1 = calculateTeamScore(team1);
            int scoreTeam2 = calculateTeamScore(team2);
            int winnerId = (winner != null) ? winner.getTeamId() : -1;

            MatchDto matchDto = new MatchDto(
                    0,
                    team1.getTeamId(),
                    team2.getTeamId(),
                    winnerId,
                    scoreTeam1,
                    scoreTeam2,
                    date
            );

            int matchId = dbService.getMatchRepository().save(matchDto);
            this.id = matchId;

            System.out.println("✅ Match saved with ID: " + matchId +
                    " | Score team1: " + scoreTeam1 + " | Score team2: " + scoreTeam2);
        } catch (Exception e) {
            System.err.println("❌ Error while saving match: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Calculates the team score based on brawler damage stats, winner bonus, and death penalty.
     */
    private int calculateTeamScore(Team team) {
        int score = team.getBrawler1().getAttackDamage() + team.getBrawler1().getSuperDamage()
                + team.getBrawler2().getAttackDamage() + team.getBrawler2().getSuperDamage();

        if (team == winner) score += 500;

        boolean b1Dead = team.getBrawler1().getHealth() <= 0;
        boolean b2Dead = team.getBrawler2().getHealth() <= 0;
        if (b1Dead && b2Dead) score -= 300;

        return score;
    }

    /** Adds a listener to track property changes (e.g. health, game over, etc.) */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    /** Removes a registered property change listener */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    public Team getWinner() { return winner; }
    public Team getFirstTeam() { return battleSimulator.getFirstTeam(); }
    public Team getSecondTeam() { return battleSimulator.getSecondTeam(); }
    public LocalDateTime getDate() { return date; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
}
