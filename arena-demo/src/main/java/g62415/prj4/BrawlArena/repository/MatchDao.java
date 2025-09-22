package g62415.prj4.BrawlArena.repository;

import g62415.prj4.BrawlArena.dto.MatchDto;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MatchDao implements Dao<Integer, MatchDto> {
    private final Connection connection;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public MatchDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "Connection is required");
    }

    @Override
    public Optional<MatchDto> findById(Integer id) {
        String sql = "SELECT * FROM matchs WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToDto(rs));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Sélection impossible", e);
        }
        return Optional.empty();
    }

    @Override
    public List<MatchDto> findAll() {
        List<MatchDto> list = new ArrayList<>();
        String sql = "SELECT * FROM matchs";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToDto(rs));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Sélection impossible", e);
        }
        return list;
    }

    private MatchDto mapResultSetToDto(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int team1Id = rs.getInt("team1_id");
        int team2Id = rs.getInt("team2_id");
        int winnerId = rs.getInt("winner_id");
        int score1 = rs.getInt("score_team1");
        int score2 = rs.getInt("score_team2");
        LocalDateTime date = LocalDateTime.parse(rs.getString("date"), formatter);
        return new MatchDto(id, team1Id, team2Id, winnerId, score1, score2, date);
    }

    @Override
    public Integer save(MatchDto matchDto) {
        String sql = "SELECT COUNT(*) FROM matchs WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, matchDto.id());
            ResultSet rs = stmt.executeQuery();
            boolean exists = rs.next() && rs.getInt(1) > 0;

            if (exists) {
                int result = update(matchDto);
                return result > 0 ? matchDto.id() : -1;
            } else {
                return insert(matchDto);
            }        } catch (SQLException e) {
            throw new RepositoryException("Sauvegarde impossible", e);
        }
    }

    private int insert(MatchDto dto) {
        String sql = """
            INSERT INTO matchs (team1_id, team2_id, winner_id, score_team1, score_team2, date)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatementWithMatchDto(stmt, dto);
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Insertion impossible", e);
        }
    }

    private int update(MatchDto dto) {
        String sql = """
            UPDATE matchs SET team1_id = ?, team2_id = ?, winner_id = ?, score_team1 = ?, score_team2 = ?, date = ?
            WHERE id = ?
        """;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            fillStatementWithMatchDto(stmt, dto);
            stmt.setInt(7, dto.id());
            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Mise à jour impossible", e);
        }
    }

    private void fillStatementWithMatchDto(PreparedStatement stmt, MatchDto dto) throws SQLException {
        stmt.setInt(1, dto.team1Id());
        stmt.setInt(2, dto.team2Id());
        stmt.setInt(3, dto.winnerId());
        stmt.setInt(4, dto.scoreTeam1());
        stmt.setInt(5, dto.scoreTeam2());
        stmt.setString(6, formatter.format(dto.date()));
    }

    @Override
    public void deleteById(Integer id) {
        try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM matchs WHERE id = ?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Suppression impossible", e);
        }
    }
}
