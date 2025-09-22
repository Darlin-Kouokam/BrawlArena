package g62415.prj4.BrawlArena.repository;

import g62415.prj4.BrawlArena.dto.BrawlerDto;
import g62415.prj4.BrawlArena.model.Rarity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BrawlerRepositoryTest {

    private BrawlerDao brawlerDao;
    private BrawlerRepository brawlerRepository;
    private BrawlerDto shelly;

    @BeforeEach
    void setUp() {
        shelly = new BrawlerDto(1, "Shelly", 3000, 1200, 2000, Rarity.FIRST_BRAWLER);
        brawlerDao = mock(BrawlerDao.class);

        when(brawlerDao.findAll()).thenReturn(List.of(shelly));

        brawlerRepository = new BrawlerRepository(brawlerDao);
    }

    @Test
    void testFindByIdExistsInCache() {
        when(brawlerDao.findById(1)).thenReturn(Optional.of(shelly));
        Optional<BrawlerDto> result = brawlerRepository.findById(1);
        assertTrue(result.isPresent());
        assertEquals(shelly, result.get());
        verify(brawlerDao, times(0)).findById(1); // car déjà en cache
    }

    @Test
    void testFindByIdNotInCacheButInDao() {
        BrawlerDto nita = new BrawlerDto(2, "Nita", 3400, 1000, 1500, Rarity.RARE);
        when(brawlerDao.findById(2)).thenReturn(Optional.of(nita));

        Optional<BrawlerDto> result = brawlerRepository.findById(2);
        assertTrue(result.isPresent());
        assertEquals(nita, result.get());
        verify(brawlerDao, times(1)).findById(2);
    }

    @Test
    void testFindByIdNotExistsAnywhere() {
        when(brawlerDao.findById(99)).thenReturn(Optional.empty());

        Optional<BrawlerDto> result = brawlerRepository.findById(99);
        assertTrue(result.isEmpty());
        verify(brawlerDao, times(1)).findById(99);
    }

    @Test
    void testSaveBrawler() {
        BrawlerDto colt = new BrawlerDto(0, "Colt", 2800, 1300, 2100, Rarity.TROPHY_ROAD);
        when(brawlerDao.save(colt)).thenReturn(5);

        int resultId = brawlerRepository.save(colt);
        assertEquals(5, resultId);
        verify(brawlerDao).save(colt);
    }

    @Test
    void testDeleteById() {
        brawlerRepository.deleteById(1);
        verify(brawlerDao).deleteById(1);
    }

    @Test
    void testFindAll() {
        List<BrawlerDto> all = brawlerRepository.findAll();
        assertEquals(1, all.size());
        assertEquals(shelly, all.get(0));
    }
}
