package g62415.prj4.BrawlArena.model;

import java.time.LocalDateTime;

/**
 * Represents a single match entry in the match history view.
 * Contains the essential display information: date, team names, scores, and winner.
 */
public class MatchRow {

    /** The date and time of the match */
    private final LocalDateTime date;

    /** Name of the first team */
    private final String team1;

    /** Score of the first team */
    private final int score1;

    /** Name of the second team */
    private final String team2;

    /** Score of the second team */
    private final int score2;

    /** Name of the winning team */
    private final String winner;

    /**
     * Constructs a MatchRow object with the necessary information for display.
     *
     * @param date   the date and time of the match
     * @param team1  the name of team 1
     * @param score1 the score of team 1
     * @param team2  the name of team 2
     * @param score2 the score of team 2
     * @param winner the name of the winning team
     */
    public MatchRow(LocalDateTime date, String team1, int score1, String team2, int score2, String winner) {
        this.date = date;
        this.team1 = team1;
        this.score1 = score1;
        this.team2 = team2;
        this.score2 = score2;
        this.winner = winner;
    }

    /**
     * @return the date and time of the match
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * @return the name of the first team
     */
    public String getTeam1() {
        return team1;
    }

    /**
     * @return the score of the first team
     */
    public int getScore1() {
        return score1;
    }

    /**
     * @return the name of the second team
     */
    public String getTeam2() {
        return team2;
    }

    /**
     * @return the score of the second team
     */
    public int getScore2() {
        return score2;
    }

    /**
     * @return the name of the winning team
     */
    public String getWinner() {
        return winner;
    }
}
