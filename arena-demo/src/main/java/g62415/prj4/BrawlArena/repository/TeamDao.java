package g62415.prj4.BrawlArena.repository;

import g62415.prj4.BrawlArena.dto.BrawlerDto;
import g62415.prj4.BrawlArena.dto.TeamDto;
import g62415.prj4.BrawlArena.model.Brawler;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TeamDao implements Dao<Integer, TeamDto> {

    private final Connection connection;

    public TeamDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "Connection is required");
    }

    @Override
    public Optional<TeamDto> findById(Integer id) {
        String sql = "SELECT * FROM teams WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("name");
                    int b1 = rs.getInt("brawler1");
                    int b2 = rs.getInt("brawler2");
                    return Optional.of(new TeamDto(id, name, b1, b2));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Selection impossible", e);
        }
        return Optional.empty();
    }

    @Override
    public List<TeamDto> findAll() {
        List<TeamDto> teams = new ArrayList<>();
        String sql = "SELECT * FROM teams";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int b1 = rs.getInt("brawler1");
                int b2 = rs.getInt("brawler2");
                teams.add(new TeamDto(id, name, b1, b2));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur lors du chargement des équipes", e);
        }
        return teams;
    }

    @Override
    public Integer save(TeamDto dto) {
        if (dto.teamId() != 0) {
            update(dto);
            return dto.teamId();
        } else {
            return insert(dto);
        }
    }

    private int insert(TeamDto dto) {
        String sql = "INSERT INTO teams(name, brawler1, brawler2) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, dto.name());
            stmt.setInt(2, dto.brawler1Id());
            stmt.setInt(3, dto.brawler2Id());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Insertion impossible", e);
        }
        return -1;
    }

    private void update(TeamDto dto) {
        String sql = "UPDATE teams SET name = ?, brawler1 = ?, brawler2 = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, dto.name());
            stmt.setInt(2, dto.brawler1Id());
            stmt.setInt(3, dto.brawler2Id());
            stmt.setInt(4, dto.teamId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Mise à jour impossible", e);
        }
    }

    @Override
    public void deleteById(Integer id) {
        String sql = "DELETE FROM teams WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Suppression impossible", e);
        }
    }
}
