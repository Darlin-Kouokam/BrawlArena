package g62415.prj4.BrawlArena.repository;

import static org.junit.jupiter.api.Assertions.*;

import g62415.prj4.BrawlArena.dto.TeamDto;
import org.junit.jupiter.api.*;

import java.sql.*;
import java.util.*;

class TeamDaoTest {
    private static Connection connection;
    private TeamDao dao;

    @BeforeAll
    static void setupDatabase() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS teams (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    brawler1 INTEGER NOT NULL,
                    brawler2 INTEGER NOT NULL
                )
            """);
        }
    }

    @BeforeEach
    void setup() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS teams");
            stmt.execute("""
                CREATE TABLE teams (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    brawler1 INTEGER NOT NULL,
                    brawler2 INTEGER NOT NULL
                )
            """);
            stmt.execute("""
                INSERT INTO teams (name, brawler1, brawler2) VALUES
                ('Red Team', 1, 2),
                ('Blue Team', 3, 4),
                ('Green Team', 5, 6)
            """);
        }
        dao = new TeamDao(connection);
    }

    @AfterAll
    static void tearDown() throws SQLException {
        connection.close();
    }

    @Test
    void testFindById() {
        Optional<TeamDto> result = dao.findById(1);
        assertTrue(result.isPresent());
        assertEquals("Red Team", result.get().name());
        assertEquals(1, result.get().brawler1Id());
        assertEquals(2, result.get().brawler2Id());
    }

    @Test
    void testFindAll() {
        List<TeamDto> result = dao.findAll();
        assertEquals(3, result.size());
    }

    @Test
    void testSaveInsert() {
        TeamDto team = new TeamDto(0, "Yellow", 7, 8);
        int id = dao.save(team);
        assertTrue(id > 0);
    }

    @Test
    void testSaveUpdate() {
        TeamDto updated = new TeamDto(1, "Red Updated", 10, 11);
        int id = dao.save(updated);
        assertEquals(1, id);
        Optional<TeamDto> found = dao.findById(1);
        assertTrue(found.isPresent());
        assertEquals("Red Updated", found.get().name());
    }

    @Test
    void testDelete() {
        dao.deleteById(1);
        assertTrue(dao.findById(1).isEmpty());
    }
}
