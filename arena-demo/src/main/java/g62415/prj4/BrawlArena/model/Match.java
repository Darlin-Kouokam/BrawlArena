package g62415.prj4.BrawlArena.model;

import java.time.LocalDateTime;

/**
 * Represents a match between two teams in the Arena Brawl game.
 * Each match is linked to a {@link BattleSimulator} that handles combat logic.
 * Contains the teams, scores, match date, and match status.
 */
public class Match {

    /** Unique identifier for the match */
    private int id;

    /** First team */
    private Team team1;

    /** Second team */
    private Team team2;

    /** Date and time of the match */
    private LocalDateTime date;

    /** Battle simulator for this match */
    private BattleSimulator battleSimulator;

    /** Whether the match is over */
    private Boolean isOver;

    /** Winning team of the match */
    private Team winner;

    /**
     * Constructs a new match between two teams.
     * Initializes the battle simulator and sets the date to now.
     *
     * @param team1 The first team.
     * @param team2 The second team.
     */
    public Match(Team team1, Team team2) {
        this.team1 = team1;
        this.team2 = team2;
        this.date = LocalDateTime.now();
        this.battleSimulator = new BattleSimulator(team1, team2);
        this.isOver = false;
    }

    /**
     * Starts the score calculation in the {@link BattleSimulator}.
     */
    public void score() {
        battleSimulator.calculScore();
    }

    /**
     * @return the final score of the first team.
     */
    public int getScoreFirstTeam() {
        return battleSimulator.getScoreFirstTeam();
    }

    /**
     * @return the final score of the second team.
     */
    public int getScoreSecondTeam() {
        return battleSimulator.getScoreSecondTeam();
    }

    /**
     * @return the match identifier.
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the match identifier.
     *
     * @param id The ID to set.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * @return the winning team of the match.
     */
    public Team getWinner() {
        return winner;
    }

    /**
     * Sets the winning team.
     *
     * @param winner The winning team.
     */
    public void setWinner(Team winner) {
        this.winner = winner;
    }

    /**
     * @return the first team.
     */
    public Team getTeam1() {
        return team1;
    }

    /**
     * @return the second team.
     */
    public Team getTeam2() {
        return team2;
    }

    /**
     * @return the date and time of the match.
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Sets the date of the match (useful for testing or loading).
     *
     * @param date The date to set.
     */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    /**
     * @return true if the match is over.
     */
    public boolean isOver() {
        return isOver;
    }

    /**
     * @return the team that started the match.
     */
    public Team getFirstTeam() {
        return battleSimulator.getFirstTeam();
    }

    /**
     * @return the second team in the match order.
     */
    public Team getSecondTeam() {
        return battleSimulator.getSecondTeam();
    }

    /**
     * Placeholder method for future advanced score calculations.
     * (Currently empty, can be filled if more rules are added.)
     */
    public void calculateScores() {
        // To be implemented if needed
    }
}
