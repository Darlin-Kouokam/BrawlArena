package g62415.prj4.BrawlArena.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;


public record MatchDto(
        int id,
        int team1Id,
        int team2Id,
        int winnerId,
        int scoreTeam1,
        int scoreTeam2,
        LocalDateTime date
) {}