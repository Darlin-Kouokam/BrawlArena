package g62415.prj4.BrawlArena.util;

import g62415.prj4.BrawlArena.dto.BrawlerDto;
import g62415.prj4.BrawlArena.dto.MatchDto;
import g62415.prj4.BrawlArena.dto.TeamDto;
import g62415.prj4.BrawlArena.model.Brawler;
import g62415.prj4.BrawlArena.model.Match;
import g62415.prj4.BrawlArena.model.Team;
import g62415.prj4.BrawlArena.repository.*;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class DatabaseService {

    private static Properties properties = null;
    private static Connection connection;

    private final BrawlerRepository brawlerRepository;
    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;

    private static Properties loadProperties() {
        if (properties == null) {
            properties = new Properties();
            try (InputStream input = DatabaseService.class.getClassLoader().getResourceAsStream("database.properties")) {
                if (input == null) {
                    throw new RepositoryException("Fichier database.properties introuvable dans les ressources");
                }
                properties.load(input);
            } catch (IOException e) {
                throw new RepositoryException("Erreur lors du chargement du fichier properties", e);
            }
        }
        return properties;
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            loadProperties();
            String url = properties.getProperty("db.url");
            String user = properties.getProperty("db.user");
            String password = properties.getProperty("db.password");
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ex) {
            throw new RepositoryException("Fermeture impossible", ex);
        }
    }

    public static void initializeDatabase() throws SQLException {
        String[] createTableQueries = {
                """
                CREATE TABLE IF NOT EXISTS Brawler (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    health INTEGER NOT NULL,
                    attack_damage INTEGER NOT NULL,
                    super_damage INTEGER NOT NULL,
                    rarity TEXT NOT NULL
                );
                """,
                """
                CREATE TABLE IF NOT EXISTS Teams (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    brawler1_id INTEGER,
                    brawler2_id INTEGER,
                    FOREIGN KEY (brawler1_id) REFERENCES Brawler(id),
                    FOREIGN KEY (brawler2_id) REFERENCES Brawler(id)
                );
                """,
                """
                CREATE TABLE IF NOT EXISTS Matchs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    team1_id INTEGER,
                    team2_id INTEGER,
                    winner_id INTEGER,
                    score_team1 INTEGER,
                    score_team2 INTEGER,
                    date TEXT,
                    FOREIGN KEY(team1_id) REFERENCES Teams(id),
                    FOREIGN KEY(team2_id) REFERENCES Teams(id),
                    FOREIGN KEY(winner_id) REFERENCES Teams(id)
                );
                """
        };

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String query : createTableQueries) {
                stmt.execute(query);
            }
        }
    }

    public static void resetDatabase() throws SQLException {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM Matchs");
            stmt.executeUpdate("DELETE FROM Teams");
            stmt.executeUpdate("DELETE FROM Brawler");
            stmt.executeUpdate("DELETE FROM sqlite_sequence");

            System.out.println("🧹 Base de données réinitialisée avec succès.");
        }
    }

    public DatabaseService() {
        try {
            Connection conn = getConnection();
            this.brawlerRepository = new BrawlerRepository(new BrawlerDao(conn));
            this.matchRepository = new MatchRepository(new MatchDao(conn));
            this.teamRepository = new TeamRepository(new TeamDao(conn));
        } catch (SQLException e) {
            throw new RuntimeException("❌ Erreur de création du DatabaseService : " + e.getMessage(), e);
        }
    }

    public int saveBrawler(Brawler brawler) {
        BrawlerDto dto = new BrawlerDto(brawler.getId(), brawler.getName(), brawler.getHealth(),
                brawler.getAttackDamage(), brawler.getSuperDamage(), brawler.getRarity());
        return brawlerRepository.save(dto);
    }

    public int saveTeam(Team team) {
        TeamDto dto = new TeamDto(0, team.getName(), team.getBrawler1().getId(), team.getBrawler2().getId());
        return teamRepository.save(dto);
    }

    public int saveMatch(Match match) {
        MatchDto dto = new MatchDto(
                0,
                match.getTeam1().getTeamId(),
                match.getTeam2().getTeamId(),
                match.getWinner().getTeamId(),
                match.getScoreFirstTeam(),
                match.getScoreSecondTeam(),
                match.getDate()
        );
        return matchRepository.save(dto);
    }

    public BrawlerRepository getBrawlerRepository() {
        return brawlerRepository;
    }

    public TeamRepository getTeamRepository() {
        return teamRepository;
    }

    public MatchRepository getMatchRepository() {
        return matchRepository;
    }
}
