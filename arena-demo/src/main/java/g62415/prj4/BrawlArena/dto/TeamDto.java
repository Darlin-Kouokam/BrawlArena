package g62415.prj4.BrawlArena.dto;

import g62415.prj4.BrawlArena.model.Brawler;

public record TeamDto(
        int teamId,
        String name,
        int brawler1Id,
        int brawler2Id
) { }