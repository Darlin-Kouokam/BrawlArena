package g62415.prj4.BrawlArena.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import g62415.prj4.BrawlArena.dto.MatchDto;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.*;

public class MatchRepositoryTest {

    private MatchDao mockMatchDao;

    @BeforeEach
    public void setUp() {
        mockMatchDao = Mockito.mock(MatchDao.class);
    }

    @Test
    public void testConstructorWithNullDao() {
        assertThrows(NullPointerException.class, () -> new MatchRepository(null));
    }

    @Test
    public void testFindByIdExistingMatch() {
        int matchId = 1;
        MatchDto matchDto = new MatchDto(matchId, 1, 2, 1, 10, 8, LocalDateTime.of(2025, 4, 4, 0, 0));

        when(mockMatchDao.findAll()).thenReturn(List.of());
        when(mockMatchDao.findById(matchId)).thenReturn(Optional.of(matchDto));

        MatchRepository repository = new MatchRepository(mockMatchDao);

        Optional<MatchDto> result = repository.findById(matchId);

        assertTrue(result.isPresent());
        assertEquals(matchId, result.get().id());
        assertEquals(LocalDateTime.of(2025, 4, 4, 0, 0), result.get().date());

        verify(mockMatchDao).findAll();
        verify(mockMatchDao).findById(matchId);
    }

    @Test
    public void testFindByIdNonExistingMatch() {
        int matchId = 999;

        when(mockMatchDao.findAll()).thenReturn(List.of());
        when(mockMatchDao.findById(matchId)).thenReturn(Optional.empty());

        MatchRepository repository = new MatchRepository(mockMatchDao);

        Optional<MatchDto> result = repository.findById(matchId);

        assertFalse(result.isPresent());
        verify(mockMatchDao).findAll();
        verify(mockMatchDao).findById(matchId);
    }

    @Test
    public void testFindAll() {
        List<MatchDto> matches = Arrays.asList(
                new MatchDto(1, 10, 20, 10, 5, 4, LocalDateTime.of(2025, 1, 15, 0, 0)),
                new MatchDto(2, 11, 21, 11, 6, 3, LocalDateTime.of(2025, 2, 20, 0, 0))
        );

        when(mockMatchDao.findAll()).thenReturn(matches);

        MatchRepository repository = new MatchRepository(mockMatchDao);

        List<MatchDto> result = repository.findAll();

        assertEquals(2, result.size());
        verify(mockMatchDao, times(1)).findAll();
    }

    @Test
    public void testSave() {
        int generatedId = 42;
        MatchDto dto = new MatchDto(0, 1, 2, 2, 15, 13, LocalDateTime.of(2025, 4, 4, 14, 30));

        when(mockMatchDao.findAll()).thenReturn(List.of());
        when(mockMatchDao.save(dto)).thenReturn(generatedId);
        when(mockMatchDao.findById(generatedId)).thenReturn(Optional.of(dto));

        MatchRepository repository = new MatchRepository(mockMatchDao);

        int result = repository.save(dto);

        assertEquals(generatedId, result);
        verify(mockMatchDao).save(dto);

        Optional<MatchDto> cachedMatch = repository.findById(generatedId);
        assertTrue(cachedMatch.isPresent());
        assertEquals(dto.date(), cachedMatch.get().date());
    }

    @Test
    public void testDeleteById() {
        int matchId = 5;

        when(mockMatchDao.findAll()).thenReturn(List.of());

        MatchRepository repository = new MatchRepository(mockMatchDao);

        repository.deleteById(matchId);

        verify(mockMatchDao).deleteById(matchId);
    }
}
