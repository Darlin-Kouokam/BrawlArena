package g62415.prj4.BrawlArena.repository;

import g62415.prj4.BrawlArena.dto.MatchDto;
import g62415.prj4.BrawlArena.util.DatabaseService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import java.sql.SQLException;

public class MatchRepository implements Repository<Integer, MatchDto>, AutoCloseable {

    private final MatchDao matchDao;
    private final Map<Integer, MatchDto> matchCache;

    public MatchRepository() throws SQLException {
        this(new MatchDao(g62415.prj4.BrawlArena.util.DatabaseService.getConnection()));
    }

    public MatchRepository(MatchDao matchDao) {
        this.matchDao = Objects.requireNonNull(matchDao, "MatchDao is required");
        this.matchCache = new ConcurrentHashMap<>();
        loadCache();
    }

    private void loadCache() {
        for (MatchDto dto : matchDao.findAll()) {
            matchCache.put(dto.id(), dto);
        }
    }

    @Override
    public Optional<MatchDto> findById(Integer id) {
        return Optional.ofNullable(matchCache.get(id))
                .or(() -> {
                    Optional<MatchDto> match = matchDao.findById(id);
                    match.ifPresent(m -> matchCache.put(id, m));
                    return match;
                });
    }

    @Override
    public List<MatchDto> findAll() {
        return new ArrayList<>(matchCache.values());
    }

    @Override
    public Integer save(MatchDto dto) {
        int id = matchDao.save(dto);
        if (id != -1) {
            matchDao.findById(id).ifPresent(m -> matchCache.put(id, m));
        }
        return id;
    }

    @Override
    public void deleteById(Integer id) {
        matchDao.deleteById(id);
        matchCache.remove(id);
    }

    @Override
    public void close() {
        DatabaseService.closeConnection();
    }
}
