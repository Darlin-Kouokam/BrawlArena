package g62415.prj4.BrawlArena.repository;

import g62415.prj4.BrawlArena.dto.BrawlerDto;
import g62415.prj4.BrawlArena.model.Rarity;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
class BrawlerDaoTest {

    private static Connection connection;
    private BrawlerDao dao;

    private final BrawlerDto shelly = new BrawlerDto(1, "Shelly", 3200, 1200, 3000, Rarity.FIRST_BRAWLER);

    @BeforeAll
    static void setupDatabase() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = connection.createStatement()) {
            // Only create the table once in the BeforeAll method
            stmt.execute("DROP TABLE IF EXISTS Brawler");
            stmt.execute("""
            CREATE TABLE Brawler (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                health INTEGER NOT NULL,
                attack_damage INTEGER NOT NULL,
                super_damage INTEGER NOT NULL,
                rarity TEXT NOT NULL
            )
            """);
        }
    }

    @BeforeEach
    void setup() throws SQLException {
        // Don't recreate the table structure, just clean and repopulate data
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM Brawler");
            stmt.execute("DELETE FROM sqlite_sequence WHERE name = 'Brawler'");

            stmt.execute("""
            INSERT INTO Brawler (name, health, attack_damage, super_damage, rarity) VALUES
            ('Shelly', 3200, 1200, 3000, 'FIRST_BRAWLER'),
            ('Colt', 2800, 1500, 2500, 'TROPHY_ROAD'),
            ('Nita', 3400, 1100, 1500, 'TROPHY_ROAD')
            """);
        }
        dao = new BrawlerDao(connection);
    }

    @AfterEach
    void cleanDatabase() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM Brawler");
            stmt.execute("DELETE FROM sqlite_sequence WHERE name = 'Brawler'");
        }
    }

    @AfterAll
    static void closeDatabase() throws SQLException {
        connection.close();
    }

    @Test
    void testFindByIdExist() {
        Optional<BrawlerDto> result = dao.findById(1);
        assertTrue(result.isPresent());
        assertEquals(shelly, result.get());
    }

    @Test
    void testFindByIdDoesNotExist() {
        Optional<BrawlerDto> result = dao.findById(999);
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindAll() {
        List<BrawlerDto> result = dao.findAll();
        assertEquals(3, result.size());
    }

    @Test
    void testInsertBrawler() {
        BrawlerDto dynamike = new BrawlerDto(0, "Dynamike", 2800, 1900, 2400, Rarity.TROPHY_ROAD);
        int newId = dao.save(dynamike);
        assertTrue(newId > 0);
        assertTrue(dao.findById(newId).isPresent());
    }

    @Test
    void testDeleteBrawler() {
        dao.deleteById(1);
        assertTrue(dao.findById(1).isEmpty());
    }
}