package g62415.prj4.BrawlArena.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BattleSimulatorTest {

    private BattleSimulator battleSimulator;
    private Team team1;
    private Team team2;

    @BeforeEach
    void setUp() {
        // Create brawlers with valid constructor
        Brawler b1 = new Brawler("Brawler1", 100, 20, 30, Rarity.LEGENDARY);
        Brawler b2 = new Brawler("Brawler2", 90, 18, 28, Rarity.RARE);
        Brawler b3 = new Brawler("Brawler3", 110, 15, 25, Rarity.EPIC);
        Brawler b4 = new Brawler("Brawler4", 95, 17, 26, Rarity.LEGENDARY);

        // Create teams
        team1 = new Team(1, "Team One", b1, b2);
        team2 = new Team(2, "Team Two", b3, b4);

        // Initialize BattleSimulator
        battleSimulator = new BattleSimulator(team1, team2);
    }

    @Test
    void testChoiceTeamRandomness() {
        battleSimulator.choiceTeam(team1, team2);
        // One of the teams must be first or second
        assertTrue(battleSimulator.getFirstTeam() == team1 || battleSimulator.getFirstTeam() == team2);
        assertNotEquals(battleSimulator.getFirstTeam(), battleSimulator.getSecondTeam());
    }

    @Test
    void testAttackDamageAffectsHealth() {
        Brawler attacker = team1.getActiveBrawlers();
        Brawler defender = team2.getActiveBrawlers();
        int healthBefore = defender.getHealth();

        battleSimulator.attack(attacker, defender, 10); // Random guess value

        assertTrue(defender.getHealth() < healthBefore); // Health must decrease
    }

    @Test
    void testDefenseIncreasesHealth() {
        Brawler defender = team1.getActiveBrawlers();
        defender.takeDamage(30);
        int healthBefore = defender.getHealth();

        battleSimulator.defense(defender, 5); // Random guess value

        assertTrue(defender.getHealth() >= healthBefore); // Health should increase or stay
    }

    @Test
    void testIsBattleOverFalseInitially() {
        assertFalse(battleSimulator.isBattleOver());
    }

    @Test
    void testIsBattleOverTrueWhenTeamDefeated() {
        // Manually kill both brawlers in team1
        team1.getBrawler1().setHealth(0);
        team1.getBrawler2().setHealth(0);

        assertTrue(battleSimulator.isBattleOver());
        assertEquals(team2, battleSimulator.getWinner());
    }


    @Test
    void testChangeBrawlerMethods() {
        assertEquals(team1.getBrawler1(), team1.getActiveBrawlers());
        battleSimulator.changeBrawlerFirstTeam();
        assertEquals(team1.getBrawler2(), team1.getActiveBrawlers());

        assertEquals(team2.getBrawler1(), team2.getActiveBrawlers());
        battleSimulator.changeBrawlerSecondTeam();
        assertEquals(team2.getBrawler2(), team2.getActiveBrawlers());
    }
}
