package g62415.prj4.BrawlArena.repository;

import g62415.prj4.BrawlArena.dto.BrawlerDto;
import g62415.prj4.BrawlArena.model.Brawler;
import g62415.prj4.BrawlArena.model.Rarity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class BrawlerDao implements Dao<Integer, BrawlerDto> {
    private final Connection connection;

    public BrawlerDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "Connection is required");
    }

    @Override
    public Optional<BrawlerDto> findById(Integer id) {
        String sql = "SELECT * FROM Brawler WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("name");
                    int health = rs.getInt("health");
                    int attackDamage = rs.getInt("attack_damage");
                    int superDamage = rs.getInt("super_damage");
                    Rarity rarity = Rarity.valueOf(rs.getString("rarity"));
                    return Optional.of(new BrawlerDto(id, name, health, attackDamage, superDamage, rarity));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Selection impossible", e);
        }
        return Optional.empty();
    }

    @Override
    public List<BrawlerDto> findAll() {
        List<BrawlerDto> list = new ArrayList<>();
        String sql = "SELECT * FROM Brawler";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int health = rs.getInt("health");
                int attackDamage = rs.getInt("attack_damage");
                int superDamage = rs.getInt("super_damage");
                Rarity rarity = Rarity.valueOf(rs.getString("rarity"));
                list.add(new BrawlerDto(id, name, health, attackDamage, superDamage, rarity));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Selection impossible", e);
        }
        return list;
    }

    @Override
    public Integer save(BrawlerDto brawlerDto) {
        int result = -1;
        String sql = "SELECT COUNT(*) FROM Brawler WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, brawlerDto.id());
            ResultSet rs = stmt.executeQuery();
            boolean exists = rs.next() && rs.getInt(1) > 0;

            if (exists) {
                if (update(brawlerDto) > 0) {
                    result = brawlerDto.id();
                }
            } else {
                result = insert(brawlerDto);
            }
            return result;
        } catch (SQLException e) {
            throw new RepositoryException("Sauvegarde impossible", e);
        }
    }

    private int insert(BrawlerDto brawlerDto) {
        String sql = "INSERT INTO Brawler(name, health, attack_damage, super_damage, rarity) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, brawlerDto.name());
            stmt.setInt(2, brawlerDto.health());
            stmt.setInt(3, brawlerDto.attackDamage());
            stmt.setInt(4, brawlerDto.superDamage());
            stmt.setString(5, brawlerDto.rarity().name());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Insertion impossible", e);
        }
        return -1;
    }

    @Override
    public void deleteById(Integer id) {
        String sql = "DELETE FROM Brawler WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Suppression impossible", e);
        }
    }

    private int update(BrawlerDto brawlerDto) {
        String sql = "UPDATE Brawler SET name = ?, health = ?, attack_damage = ?, super_damage = ?, rarity = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, brawlerDto.name());
            stmt.setInt(2, brawlerDto.health());
            stmt.setInt(3, brawlerDto.attackDamage());
            stmt.setInt(4, brawlerDto.superDamage());
            stmt.setString(5, brawlerDto.rarity().name());
            stmt.setInt(6, brawlerDto.id());
            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Sauvegarde impossible", e);
        }
    }
}
