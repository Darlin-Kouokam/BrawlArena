package g62415.prj4.BrawlArena.model;

import java.util.List;
import java.util.ArrayList;

/**
 * Represents a team of two brawlers in the BrawlArena game.
 * Each team has an ID, a name, two brawlers, and one active brawler at a time.
 */
public class Team {

    private int teamId;
    private String name;
    private Brawler brawler1;
    private Brawler brawler2;
    private Brawler activeBrawler;
    private List<Brawler> brawlersTeam;

    /**
     * Constructs a team with the given ID, name, and two brawlers.
     * The first brawler is active by default.
     *
     * @param teamId   the ID of the team.
     * @param name     the name of the team.
     * @param brawler1 the first brawler.
     * @param brawler2 the second brawler.
     */
    public Team(int teamId, String name, Brawler brawler1, Brawler brawler2) {
        this.teamId = teamId;
        this.name = name;
        this.brawler1 = brawler1;
        this.brawler2 = brawler2;
        this.activeBrawler = brawler1;
        this.brawlersTeam = new ArrayList<>();
        brawlersTeam.add(getBrawler1());
        brawlersTeam.add(getBrawler2());
    }

    /**
     * Switches the currently active brawler to the other one, if alive.
     *
     * @throws BrawlArenaException if no other brawler is alive to switch to.
     */
    public void changeBrawler() {
        if (activeBrawler == brawler1 && brawler2.isAlive()) {
            activeBrawler = brawler2;
        } else if (activeBrawler == brawler2 && brawler1.isAlive()) {
            activeBrawler = brawler1;
        } else {
            throw new BrawlArenaException("Cannot switch brawler: no other brawler is alive.");
        }
    }

    /**
     * Checks if there is another brawler alive (other than the active one).
     *
     * @return true if another brawler is alive, false otherwise.
     */
    public boolean hasAnotherBrawler() {
        return (brawler1.isAlive() && brawler1 != activeBrawler) ||
                (brawler2.isAlive() && brawler2 != activeBrawler);
    }

    /**
     * Returns the list of brawlers in this team.
     *
     * @return the list of brawlers.
     */
    public List<Brawler> getBrawlers() {
        return brawlersTeam;
    }

    /**
     * Gets the first brawler of the team.
     *
     * @return the first brawler.
     */
    public Brawler getBrawler1() {
        return brawler1;
    }

    /**
     * Gets the second brawler of the team.
     *
     * @return the second brawler.
     */
    public Brawler getBrawler2() {
        return brawler2;
    }

    /**
     * Gets the currently active brawler of the team.
     *
     * @return the active brawler.
     */
    public Brawler getActiveBrawlers() {
        return activeBrawler;
    }

    /**
     * Gets the name of the team.
     *
     * @return the team's name.
     */
    public String getName() {
        return name;
    }

    public int getTeamId() {
        return teamId;
    }

    public void setId(int team1Id) {
        this.teamId = team1Id;
    }

}
