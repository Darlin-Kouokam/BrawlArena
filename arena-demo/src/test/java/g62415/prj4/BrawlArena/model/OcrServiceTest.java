package g62415.prj4.BrawlArena.model;

import g62415.prj4.BrawlArena.model.Brawler;
import g62415.prj4.BrawlArena.model.Ocr.OcrService;
import g62415.prj4.BrawlArena.model.Rarity;
import g62415.prj4.BrawlArena.model.BrawlArenaException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link OcrService} class.
 */
public class OcrServiceTest {

    private final OcrService ocrService = new OcrService();

    /**
     * Test extracting a Brawler from a valid image (e.g., Carl, Colt, Max, etc.).
     */
    @Test
    void testExtractBrawlerFromValidImage() {
        // Test cases for Brawlers in Brawl Stars.
        String[] brawlerNames = {"Carl", "Colt", "Max", "Edgar", "Piper", "Janet", "Jacky"};

        for (String brawlerName : brawlerNames) {
            Brawler brawler = ocrService.extractBrawlerFromCard(brawlerName);
            assertNotNull(brawler, "Brawler should not be null for " + brawlerName);
            assertEquals(brawlerName.toLowerCase(), brawler.getName(), "Brawler name mismatch for " + brawlerName);
            assertTrue(brawler.getHealth() >= 0, "Health should be >= 0 for " + brawlerName);
            assertTrue(brawler.getAttackDamage() >= 0, "Attack damage should be >= 0 for " + brawlerName);
            assertTrue(brawler.getSuperDamage() >= 0, "Super damage should be >= 0 for " + brawlerName);
            assertNotNull(brawler.getRarity(), "Rarity should not be null for " + brawlerName);
        }
    }


    /**
     * Test the extraction of rarity from a valid image for different brawlers.
     */
    @Test
    void testExtractedRarityIsValidEnum() {
        String[] brawlerNames = {"Carl", "Colt", "Max", "Edgar", "Piper", "Janet", "Jacky"};

        for (String brawlerName : brawlerNames) {
            Brawler brawler = ocrService.extractBrawlerFromCard(brawlerName);
            assertNotNull(brawler.getRarity(), "Rarity should not be null for " + brawlerName);
            assertTrue(brawler.getRarity() instanceof Rarity, "Rarity should be a valid enum for " + brawlerName);
        }
    }
}
