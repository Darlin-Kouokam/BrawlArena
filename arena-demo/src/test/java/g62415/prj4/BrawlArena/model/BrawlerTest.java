package g62415.prj4.BrawlArena.model;

import g62415.prj4.BrawlArena.model.Brawler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BrawlerTest {

    private Brawler attacker;
    private Brawler defender;

    @BeforeEach
    void setUp() {
        attacker = new Brawler("Attacker", 100, 20, 50, Rarity.RARE);
        defender = new Brawler("Defender", 100, 15, 40, Rarity.RARE);
    }

    @Test
    void testTakeDamage() {
        defender.takeDamage(30);
        assertEquals(70, defender.getHealth());
    }

    @Test
    void testIsAliveTrue() {
        assertTrue(defender.isAlive());
    }

    @Test
    void testIsAliveFalse() {
        defender.setHealth(0);
        assertFalse(defender.isAlive());
    }

    @Test
    void testAttackValid() {
        attacker.attack(25, defender);
        assertEquals(75, defender.getHealth());
    }

    @Test
    void testAttackOnDeadThrowsException() {
        defender.setHealth(0);
        assertThrows(BrawlArenaException.class, () -> attacker.attack(10, defender));
    }

    @Test
    void testMoreHealthWithinLimit() {
        defender.takeDamage(20); // health: 80
        defender.moreHealth(1.25); // expected +20 -> 100 (max)
        assertEquals(100, defender.getHealth());
    }

    @Test
    void testMoreHealthNotExceedingMax() {
        defender.moreHealth(1.5);
        assertEquals(100, defender.getHealth()); // already at max
    }

}
