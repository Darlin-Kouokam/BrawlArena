package g62415.prj4.BrawlArena;

import g62415.prj4.BrawlArena.dto.BrawlerDto;
import g62415.prj4.BrawlArena.dto.MatchDto;
import g62415.prj4.BrawlArena.dto.TeamDto;
import g62415.prj4.BrawlArena.model.Rarity;
import g62415.prj4.BrawlArena.repository.BrawlerRepository;
import g62415.prj4.BrawlArena.repository.MatchRepository;
import g62415.prj4.BrawlArena.repository.TeamRepository;
import g62415.prj4.BrawlArena.util.DatabaseService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
public class TestDatabase {

    public static void main(String[] args) {
        try {
            DatabaseService.resetDatabase();
            g62415.prj4.BrawlArena.util.DatabaseService.initializeDatabase();
            System.out.println("✅ Base de données initialisée avec succès.");

            BrawlerRepository brawlerRepository = new BrawlerRepository();
            TeamRepository teamRepository = new TeamRepository();
            MatchRepository matchRepository = new MatchRepository();

            // 👉 Ajouter des brawlers
            BrawlerDto shelly = new BrawlerDto(0, "Shelly", 5000, 1500, 3000, Rarity.FIRST_BRAWLER);
            int shellyId = brawlerRepository.save(shelly);
            System.out.println("✅ Brawler Shelly ajouté : ID = " + shellyId);

            BrawlerDto colt = new BrawlerDto(0, "Colt", 3600, 2000, 2500, Rarity.TROPHY_ROAD);
            int coltId = brawlerRepository.save(colt);
            System.out.println("✅ Brawler Colt ajouté : ID = " + coltId);

            BrawlerDto nita = new BrawlerDto(0, "Nita", 5800, 1300, 2000, Rarity.TROPHY_ROAD);
            int nitaId = brawlerRepository.save(nita);
            System.out.println("✅ Brawler Nita ajouté : ID = " + nitaId);

            // 👉 Créer deux équipes (avec 2 brawlers obligatoires à la création)
            TeamDto redTeam = new TeamDto(0, "Red Team", shellyId, coltId);
            TeamDto blueTeam = new TeamDto(0, "Blue Team", nitaId, coltId);

            int redId = teamRepository.save(redTeam);
            int blueId = teamRepository.save(blueTeam);
            System.out.println("✅ Teams créées : Red = " + redId + ", Blue = " + blueId);

            // 👉 Ajouter un match complet entre les deux équipes
            MatchDto match = new MatchDto(
                    0,
                    redId,
                    blueId,
                    redId,
                    10,
                    8,
                    LocalDateTime.now()
            );
            int matchId = matchRepository.save(match);
            System.out.println("✅ Match enregistré avec succès. ID = " + matchId);

            // 🔴 RED TEAM
            Optional<TeamDto> redTeamOpt = teamRepository.findById(redId);
            if (redTeamOpt.isPresent()) {
                TeamDto redTeamData = redTeamOpt.get();
                BrawlerDto b1 = brawlerRepository.findById(redTeamData.brawler1Id()).orElseThrow();
                BrawlerDto b2 = brawlerRepository.findById(redTeamData.brawler2Id()).orElseThrow();

                System.out.println("\nÉquipe Red (ID = " + redId + "):");
                System.out.println("  Nom: " + redTeamData.name());
                System.out.println("  Membres :");
                System.out.println("    - " + b1.name() + " (ID = " + b1.id() + ")");
                System.out.println("    - " + b2.name() + " (ID = " + b2.id() + ")");
            }

            // 🔵 BLUE TEAM
            Optional<TeamDto> blueTeamOpt = teamRepository.findById(blueId);
            if (blueTeamOpt.isPresent()) {
                TeamDto blueTeamData = blueTeamOpt.get();
                BrawlerDto b1 = brawlerRepository.findById(blueTeamData.brawler1Id()).orElseThrow();
                BrawlerDto b2 = brawlerRepository.findById(blueTeamData.brawler2Id()).orElseThrow();

                System.out.println("\nÉquipe Blue (ID = " + blueId + "):");
                System.out.println("  Nom: " + blueTeamData.name());
                System.out.println("  Membres :");
                System.out.println("    - " + b1.name() + " (ID = " + b1.id() + ")");
                System.out.println("    - " + b2.name() + " (ID = " + b2.id() + ")");
            }

            // 👉 Afficher toutes les données
            System.out.println("\n📋 Données actuelles en base :");
            System.out.println("Brawlers :");
            brawlerRepository.findAll().forEach(System.out::println);

            System.out.println("Teams :");
            teamRepository.findAll().forEach(System.out::println);

            System.out.println("Matches :");
            matchRepository.findAll().forEach(System.out::println);

            // ✅ Fermeture des repositories
            brawlerRepository.close();
            teamRepository.close();
            matchRepository.close();

        } catch (SQLException e) {
            System.out.println("❌ Erreur SQL : " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("❌ Erreur inattendue : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
