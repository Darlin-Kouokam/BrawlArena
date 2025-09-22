package g62415.prj4.BrawlArena.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

class MatchTest {

    private Brawler b1, b2, b3, b4;
    private Team team1, team2;
    private Match match;

    @BeforeEach
    void setUp() {
        b1 = new Brawler("Shelly", 5000, 1500, 3000, Rarity.FIRST_BRAWLER);
        b2 = new Brawler("Colt", 3600, 2000, 2500, Rarity.TROPHY_ROAD);
        b3 = new Brawler("Nita", 5800, 1300, 2000, Rarity.TROPHY_ROAD);
        b4 = new Brawler("Jessie", 4600, 1700, 2700, Rarity.RARE);

        team1 = new Team(1, "Team Red", b1, b2);
        team2 = new Team(2, "Team Blue", b3, b4);

        match = new Match(team1, team2);
    }

    @Test
    void testMatchInitialization() {
        assertEquals(team1, match.getTeam1());
        assertEquals(team2, match.getTeam2());
        assertNotNull(match.getDate());
        assertFalse(match.isOver());
        assertNull(match.getWinner());
        assertEquals(team1, match.getFirstTeam());
        assertEquals(team2, match.getSecondTeam());
    }

    @Test
    void testSetAndGetId() {
        match.setId(42);
        assertEquals(42, match.getId());
    }

    @Test
    void testSetAndGetWinner() {
        match.setWinner(team1);
        assertEquals(team1, match.getWinner());
    }

    @Test
    void testSetAndGetDate() {
        LocalDateTime customDate = LocalDateTime.of(2025, 5, 10, 12, 30);
        match.setDate(customDate);
        assertEquals(customDate, match.getDate());
    }

    @Test
    void testScoreCalculationCallsSimulator() {
        // Should call calculScore() inside
        match.score();
        // Not testable directly unless BattleSimulator is mocked
        // But we can at least check that the returned scores are consistent types
        assertTrue(match.getScoreFirstTeam() >= 0);
        assertTrue(match.getScoreSecondTeam() >= 0);
    }
}
