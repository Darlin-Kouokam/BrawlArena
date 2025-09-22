package g62415.prj4.BrawlArena.model;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TeamTest {

    private Brawler brawler1;
    private Brawler brawler2;
    private Team team;

    @BeforeEach
    void setUp() {
        brawler1 = new Brawler("Leon", 100, 10, 20, Rarity.EPIC);
        brawler2 = new Brawler("Shelly", 120, 8, 18, Rarity.LEGENDARY);
        team = new Team(1, "Team Alpha", brawler1, brawler2);
    }

    @Test
    void testTeamInitialization() {
        assertEquals("Team Alpha", team.getName());
        assertEquals(brawler1, team.getBrawler1());
        assertEquals(brawler2, team.getBrawler2());
        assertEquals(brawler1, team.getActiveBrawlers());
        assertEquals(2, team.getBrawlers().size());
    }

    @Test
    void testChangeBrawler() {
        team.changeBrawler(); // Should change to brawler2
        assertEquals(brawler2, team.getActiveBrawlers());

        team.changeBrawler(); // Should switch back to brawler1
        assertEquals(brawler1, team.getActiveBrawlers());
    }

    @Test
    void testChangeBrawlerOnlyOneAlive() {
        brawler2.takeDamage(999); // Kill brawler2
        assertFalse(brawler2.isAlive());

        // Still possible to switch if brawler1 is active
        assertThrows(BrawlArenaException.class, team::changeBrawler);
    }

    @Test
    void testHasAnotherBrawlerTrue() {
        team.changeBrawler(); // brawler2 is now active
        assertTrue(team.hasAnotherBrawler()); // brawler1 is alive and inactive
    }

    @Test
    void testHasAnotherBrawlerFalse() {
        brawler1.takeDamage(999);
        brawler2.takeDamage(999);
        assertFalse(team.hasAnotherBrawler());
    }
}
