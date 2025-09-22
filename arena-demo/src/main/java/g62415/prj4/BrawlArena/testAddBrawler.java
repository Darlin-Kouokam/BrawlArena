package g62415.prj4.BrawlArena;

import g62415.prj4.BrawlArena.dto.BrawlerDto;
import g62415.prj4.BrawlArena.model.Rarity;
import g62415.prj4.BrawlArena.repository.BrawlerRepository;
import g62415.prj4.BrawlArena.util.DatabaseService;

import java.sql.SQLException;
import java.util.List;

public class testAddBrawler {

   public static void main(String[] args) {
       try {
           DatabaseService.initializeDatabase();
           System.out.println("✅ Base de données initialisée avec succès.");

           BrawlerRepository repository = new BrawlerRepository(); // ne PAS gérer manuellement la connexion ici

           BrawlerDto testBrawler = new BrawlerDto(0, "Shelly", 5320, 420, 840, Rarity.SUPER_RARE);
           int id = repository.save(testBrawler);
           System.out.println("✅ Brawler enregistré avec succès. ID : " + id);

           populateTestData(repository);
           List<BrawlerDto> brawlers = repository.findAll();
           System.out.println("\n📋 Liste des brawlers :");
           brawlers.forEach(System.out::println);

           repository.close(); // ✅ on ferme proprement ici
       } catch (SQLException e) {
           System.out.println("❌ Erreur SQL : " + e.getMessage());
       }
    }

    public static void populateTestData(BrawlerRepository repository) {
        BrawlerDto[] testBrawlers = {
                new BrawlerDto(0, "Shelly", 5320, 2100, 4032, Rarity.FIRST_BRAWLER),
                new BrawlerDto(0, "Nita", 5600, 1232, 560, Rarity.RARE),
                new BrawlerDto(0, "Colt", 3920, 3024, 5376, Rarity.RARE),
                new BrawlerDto(0, "Bull", 7000, 2800, 1120, Rarity.RARE),
                new BrawlerDto(0, "Jessie", 4480, 1484, 364, Rarity.RARE),
                new BrawlerDto(0, "Brock", 3360, 1456, 4368, Rarity.RARE),
                new BrawlerDto(0, "Dynamike", 3920, 2240, 3080, Rarity.RARE),
                new BrawlerDto(0, "Bo", 5040, 2184, 6048, Rarity.RARE),
                new BrawlerDto(0, "Tick", 3080, 2856, 2800, Rarity.RARE)
        };

        for (BrawlerDto b : testBrawlers) {
            repository.save(b);
        }

        System.out.println("✅ Données de test insérées avec succès.");
    }
}
