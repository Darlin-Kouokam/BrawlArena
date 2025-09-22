package g62415.prj4.BrawlArena.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

class GameTest {

    private Game game;
    private Brawler b1, b2, b3, b4;

    @BeforeEach
    void setUp() {
        game = new Game();
        b1 = new Brawler("Brawler1", 100, 20, 30, Rarity.FIRST_BRAWLER);
        b2 = new Brawler("Brawler2", 100, 25, 30, Rarity.RARE);
        b3 = new Brawler("Brawler3", 100, 15, 20, Rarity.EPIC);
        b4 = new Brawler("Brawler4", 100, 10, 40, Rarity.LEGENDARY);
        game.createMatch("Team A", "Team B", b1, b2, b3, b4);
    }


    @Test
    void testDetermineFirstTeam() {
        game.determineFirstTeam();
        assertNotNull(game.getFirstTeam().getName());
    }

    @Test
    void testExecuteAttackReducesHealth() {
        int healthBefore = b3.getHealth();
        game.executeAttack(b1, b3, 10);
        assertTrue(b3.getHealth() < healthBefore);
    }

    @Test
    void testExecuteDefenseIncreasesHealth() {
        b1.takeDamage(30);
        int healthBefore = b1.getHealth();
        game.executeDefense(b1, 0); // May recover depending on random
        assertTrue(b1.getHealth() >= healthBefore);
    }

    @Test
    void testBattleEndsWhenBrawlersAreDefeated() {
        // Réduire les points de vie à travers des attaques légitimes
        while (b3.isAlive()) {
            game.executeAttack(b1, b3, 10);
        }
        game.executeChangeBrawlerT2(); // Change vers brawler4
        while (b4.isAlive()) {
            game.executeAttack(b1, b4, 10);
        }

        assertTrue(game.isBattleOver());
        assertEquals("Team A", game.getWinner().getName());
    }

}
