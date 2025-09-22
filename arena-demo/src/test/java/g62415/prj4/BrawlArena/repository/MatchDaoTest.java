package g62415.prj4.BrawlArena.repository;

import static org.junit.jupiter.api.Assertions.*;

import g62415.prj4.BrawlArena.dto.MatchDto;
import org.junit.jupiter.api.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

class MatchDaoTest {

    private static Connection connection;
    private MatchDao dao;

    @BeforeAll
    static void setupDatabase() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS matchs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    team1_id INTEGER NOT NULL,
                    team2_id INTEGER NOT NULL,
                    winner_id INTEGER NOT NULL,
                    score_team1 INTEGER NOT NULL,
                    score_team2 INTEGER NOT NULL,
                    date TEXT NOT NULL
                )
            """);
        }
    }

    @BeforeEach
    void setup() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS matchs");
            stmt.execute("""
                CREATE TABLE matchs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    team1_id INTEGER NOT NULL,
                    team2_id INTEGER NOT NULL,
                    winner_id INTEGER NOT NULL,
                    score_team1 INTEGER NOT NULL,
                    score_team2 INTEGER NOT NULL,
                    date TEXT NOT NULL
                )
            """);

            stmt.execute("""
                INSERT INTO matchs (team1_id, team2_id, winner_id, score_team1, score_team2, date) VALUES
                (1, 2, 1, 10, 5, '2025-01-15T00:00'),
                (2, 3, 3, 8, 10, '2025-02-20T00:00'),
                (1, 3, 1, 12, 7, '2025-03-25T00:00')
            """);
        }
        dao = new MatchDao(connection);
    }

    @AfterEach
    void cleanDatabase() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM matchs");
            stmt.execute("DELETE FROM sqlite_sequence WHERE name = 'matchs'");
        }
    }

    @AfterAll
    static void closeDatabase() throws SQLException {
        connection.close();
    }

    @Test
    void testFindByIdExist() {
        Optional<MatchDto> result = dao.findById(1);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().id());
        assertEquals(LocalDateTime.of(2025, 1, 15, 0, 0), result.get().date());
    }

    @Test
    void testFindByIdDoesNotExist() {
        Optional<MatchDto> result = dao.findById(999);
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindAll() {
        List<MatchDto> result = dao.findAll();
        assertEquals(3, result.size());
    }

    @Test
    void testInsertMatch() {
        MatchDto newMatch = new MatchDto(0, 1, 2, 2, 15, 13, LocalDateTime.of(2025, 4, 30, 18, 45));
        int newId = dao.save(newMatch);
        assertTrue(newId > 0);

        Optional<MatchDto> savedMatch = dao.findById(newId);
        assertTrue(savedMatch.isPresent());
        assertEquals(LocalDateTime.of(2025, 4, 30, 18, 45), savedMatch.get().date());
    }

    @Test
    void testUpdateMatch() {
        MatchDto updatedMatch = new MatchDto(1, 1, 2, 1, 20, 18, LocalDateTime.of(2025, 5, 15, 14, 30));
        int result = dao.save(updatedMatch);
        assertEquals(1, result);

        Optional<MatchDto> savedMatch = dao.findById(1);
        assertTrue(savedMatch.isPresent());
        assertEquals(LocalDateTime.of(2025, 5, 15, 14, 30), savedMatch.get().date());
    }

    @Test
    void testDeleteMatch() {
        dao.deleteById(1);
        assertTrue(dao.findById(1).isEmpty());
    }
}
