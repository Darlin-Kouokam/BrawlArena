package g62415.prj4.BrawlArena.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import g62415.prj4.BrawlArena.dto.BrawlerDto;
import g62415.prj4.BrawlArena.dto.TeamDto;
import g62415.prj4.BrawlArena.model.Rarity;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;

import java.sql.*;
import java.util.*;
class TeamRepositoryTest {
    private TeamDao mockDao;
    private TeamRepository repository;

    @BeforeEach
    void setUp() {
        mockDao = mock(TeamDao.class);
        when(mockDao.findAll()).thenReturn(List.of());
        repository = new TeamRepository(mockDao);
    }

    @Test
    void testFindByIdCached() {
        TeamDto dto = new TeamDto(1, "Red", 1, 2);
        when(mockDao.findById(1)).thenReturn(Optional.of(dto));

        Optional<TeamDto> first = repository.findById(1);
        Optional<TeamDto> second = repository.findById(1);

        assertTrue(first.isPresent());
        assertEquals(dto, first.get());
        assertEquals(dto, second.get());
        verify(mockDao, times(1)).findById(1);
    }

    @Test
    void testFindAll() {
        TeamDto dto1 = new TeamDto(1, "Red", 1, 2);
        TeamDto dto2 = new TeamDto(2, "Blue", 3, 4);
        when(mockDao.findAll()).thenReturn(List.of(dto1, dto2));
        repository = new TeamRepository(mockDao);

        List<TeamDto> all = repository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    void testSave() {
        TeamDto dto = new TeamDto(0, "New", 5, 6);
        when(mockDao.save(dto)).thenReturn(1);
        when(mockDao.findById(1)).thenReturn(Optional.of(new TeamDto(1, "New", 5, 6)));

        int id = repository.save(dto);
        assertEquals(1, id);
    }

    @Test
    void testDelete() {
        repository.deleteById(1);
        verify(mockDao).deleteById(1);
    }
}


