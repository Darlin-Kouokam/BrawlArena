package g62415.prj4.BrawlArena.repository;

import g62415.prj4.BrawlArena.dto.BrawlerDto;
import g62415.prj4.BrawlArena.util.DatabaseService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BrawlerRepository implements Repository<Integer, BrawlerDto>, AutoCloseable {

    private final BrawlerDao brawlerDao;
    private final Map<Integer, BrawlerDto> brawlerCache;

    public BrawlerRepository() throws SQLException {
        Connection connection = g62415.prj4.BrawlArena.util.DatabaseService.getConnection();
        this.brawlerDao = new BrawlerDao(connection);
        this.brawlerCache = new ConcurrentHashMap<>();
        loadCache();
    }
    public BrawlerRepository(BrawlerDao brawlerDao) {
        this.brawlerDao = Objects.requireNonNull(brawlerDao, "BrawlerDao is required");
        this.brawlerCache = new ConcurrentHashMap<>();
        loadCache();
    }

    private void loadCache() {
        for (BrawlerDto dto : brawlerDao.findAll()) {
            brawlerCache.put(dto.id(), dto);
        }
    }

    @Override
    public Optional<BrawlerDto> findById(Integer id) {
        return Optional.ofNullable(brawlerCache.get(id))
                .or(() -> brawlerDao.findById(id));
    }

    @Override
    public List<BrawlerDto> findAll() {
        return new ArrayList<>(brawlerCache.values());
    }

    @Override
    public Integer save(BrawlerDto dto) {
        int id = brawlerDao.save(dto);
        if (id != -1) {
            brawlerCache.put(id, new BrawlerDto(id, dto.name(), dto.getHealth(), dto.getAttackDamage(), dto.getSuperDamage(), dto.getRarity()));
        }
        return id;
    }

    @Override
    public void deleteById(Integer id) {
        brawlerDao.deleteById(id);
        brawlerCache.remove(id);
    }

    @Override
    public void close() {
        DatabaseService.closeConnection();
    }
}
