package g62415.prj4.BrawlArena.repository;

import g62415.prj4.BrawlArena.dto.TeamDto;
import g62415.prj4.BrawlArena.util.DatabaseService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TeamRepository implements Repository<Integer, TeamDto>, AutoCloseable {

    private final TeamDao teamDao;
    private final Map<Integer, TeamDto> teamCache;

    public TeamRepository() throws SQLException {
        Connection connection = DatabaseService.getConnection();
        this.teamDao = new TeamDao(connection);
        this.teamCache = new ConcurrentHashMap<>();
        loadCache();
    }

    public TeamRepository(TeamDao teamDao) {
        this.teamDao = Objects.requireNonNull(teamDao, "TeamDao is required");
        this.teamCache = new ConcurrentHashMap<>();
        loadCache();
    }

    private void loadCache() {
        for (TeamDto dto : teamDao.findAll()) {
            teamCache.put(dto.teamId(), dto);
        }
    }

    @Override
    public Optional<TeamDto> findById(Integer id) {
        return Optional.ofNullable(teamCache.get(id))
                .or(() -> {
                    Optional<TeamDto> team = teamDao.findById(id);
                    team.ifPresent(t -> teamCache.put(id, t));
                    return team;
                });
    }

    @Override
    public List<TeamDto> findAll() {
        return new ArrayList<>(teamCache.values());
    }

    @Override
    public Integer save(TeamDto dto) {
        int id = teamDao.save(dto);
        teamDao.findById(id).ifPresent(t -> teamCache.put(id, t));
        return id;
    }

    @Override
    public void deleteById(Integer id) {
        teamDao.deleteById(id);
        teamCache.remove(id);
    }

    @Override
    public void close() {
        g62415.prj4.BrawlArena.util.DatabaseService.closeConnection();
    }
}
