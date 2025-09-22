package g62415.prj4.BrawlArena.model.Ocr;

import g62415.prj4.BrawlArena.model.BrawlArenaException;
import g62415.prj4.BrawlArena.model.Brawler;
import g62415.prj4.BrawlArena.model.Rarity;
import net.sourceforge.tess4j.Tesseract;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;

/**
 * OCR service that uses Tesseract to extract a Brawler's data from a card image.
 * It provides functionality to extract stats, rarity, and raw text from Brawler card images.
 */
public class OcrService {

    /**
     * Creates a configured Tesseract instance with an optional character whitelist.
     *
     * @param whitelist a string of allowed characters (null for no restriction).
     * @return a configured Tesseract instance.
     */
    private Tesseract createConfiguredTesseract(String whitelist) {
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(System.getProperty("user.dir") + "/src/main/resources/data");
        tesseract.setLanguage("eng");
        if (whitelist != null) {
            tesseract.setTessVariable("tessedit_char_whitelist", whitelist);
        }
        return tesseract;
    }

    /**
     * Extracts a Brawler object from a card image based on the given name.
     * Attempts to locate the image using both classpath and direct file paths.
     *
     * @param name the name of the Brawler (case-insensitive).
     * @return a Brawler object with extracted stats, or null if not found.
     */
    public Brawler extractBrawlerFromCard(String name) {
        if (name == null || name.trim().isEmpty()) {
            System.err.println("Invalid brawler name");
            return null;
        }

        String normalizedName = name.toUpperCase().replace(" ", "_");

        try {
            String resourcePath = "/images/BrawlersCards/" + normalizedName + ".png";
            System.out.println("Looking for image at: " + resourcePath);

            URL resource = getClass().getResource(resourcePath);
            if (resource != null) {
                File imageFile = new File(resource.getFile());
                return processImage(imageFile, name);
            }
        } catch (Exception e) {
            System.err.println("Resource access error: " + e.getMessage());
        }

        File imageFile = new File("src/main/resources/images/BrawlersCards", normalizedName + ".png");
        System.out.println("Trying direct path: " + imageFile.getAbsolutePath());

        if (!imageFile.exists()) {
            System.err.println("Image not found: " + imageFile.getAbsolutePath());

            File resourceDir = new File("src/main/resources/images/BrawlersCards");
            if (resourceDir.exists() && resourceDir.isDirectory()) {
                System.out.println("Directory content:");
                for (String file : resourceDir.list()) {
                    System.out.println(" - " + file);
                }
            } else {
                System.err.println("Card directory not found: " + resourceDir.getAbsolutePath());
            }

            return null;
        }

        return processImage(imageFile, name);
    }

    /**
     * Extracts a numerical stat (health, attack, or super damage) from a specific region of the image.
     *
     * @param image    the card image.
     * @param yPercent vertical position (as a percentage) of the stat on the image.
     * @return the extracted stat value, or 0 if none is found.
     * @throws BrawlArenaException if OCR or image processing fails.
     */
    private int extractStat(BufferedImage image, double yPercent) {
        try {
            int y = (int) (image.getHeight() * yPercent);
            int h = image.getHeight() / 14;
            int x = (int) (image.getWidth() * 0.6);
            int w = (int) (image.getWidth() * 0.35);

            BufferedImage region = enhanceImage(image.getSubimage(x, y, w, h));

            Tesseract ocr = createConfiguredTesseract("0123456789");
            ocr.setPageSegMode(7);

            String text = "";
            try {
                text = ocr.doOCR(region).replaceAll("[^0-9]", "");
            } catch (Error e) {
                ocr.setDatapath("C:/Program Files/Tesseract-OCR/tessdata");
                text = ocr.doOCR(region).replaceAll("[^0-9]", "");
            }

            return text.isEmpty() ? 0 : Integer.parseInt(text);

        } catch (Exception e) {
            throw new BrawlArenaException("Error extracting stat: " + e.getMessage());
        }
    }

    /**
     * Extracts the rarity of the Brawler from a defined region of the image.
     *
     * @param image the card image.
     * @return the detected Rarity, or FIRST_BRAWLER as fallback.
     */
    private Rarity extractRarity(BufferedImage image) {
        try {
            int y = (int) (image.getHeight() * 0.91);
            int h = image.getHeight() / 14;
            int x = (int) (image.getWidth() * 0.6);
            int w = (int) (image.getWidth() * 0.35);
            BufferedImage region = enhanceImage(image.getSubimage(x, y, w, h));

            Tesseract ocr = createConfiguredTesseract("ABCDEFGHIJKLMNOPQRSTUVWXYZ");
            String text = ocr.doOCR(region).trim().toUpperCase();

            if (text.contains("RARE")) return Rarity.RARE;
            if (text.contains("FIRST")) return Rarity.FIRST_BRAWLER;
            if (text.contains("EPIC")) return Rarity.EPIC;
            if (text.contains("TROPHY")) return Rarity.TROPHY_ROAD;
            if (text.contains("LEGENDARY")) return Rarity.LEGENDARY;
            if (text.contains("MYTHIC")) return Rarity.MYTHIC;
            if (text.contains("SUPER")) return Rarity.SUPER_RARE;

            return Rarity.RARE;

        } catch (Exception e) {
            System.err.println("Error extracting rarity: " + e.getMessage());
            return Rarity.FIRST_BRAWLER;
        }
    }

    /**
     * Enhances an image by converting it to grayscale and increasing contrast.
     *
     * @param image the original image.
     * @return a contrast-enhanced grayscale image.
     */
    private BufferedImage enhanceImage(BufferedImage image) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                Color color = new Color(image.getRGB(x, y));
                int gray = (color.getRed() + color.getGreen() + color.getBlue()) / 3;
                gray = (gray > 128) ? Math.min(255, gray + 50) : Math.max(0, gray - 50);
                Color contrasted = new Color(gray, gray, gray);
                result.setRGB(x, y, contrasted.getRGB());
            }
        }

        return result;
    }

    /**
     * Performs raw OCR on the full image, mainly for debugging or general use.
     *
     * @param name the name of the Brawler image (without extension).
     * @return the raw extracted text from the image.
     */
    public String extractText(String name) {
        File imageFile = new File("src/main/resources/images/BrawlersCards", name.toUpperCase() + ".png");
        if (!imageFile.exists()) {
            System.err.println("Image not found: " + imageFile.getPath());
            return "";
        }

        try {
            Tesseract ocr = createConfiguredTesseract(null);
            return ocr.doOCR(imageFile);
        } catch (Exception e) {
            System.err.println("Raw OCR error: " + e.getMessage());
            return "";
        }
    }

    /**
     * Reads and processes an image file to build a full Brawler object with stats and rarity.
     *
     * @param imageFile the image file to process.
     * @param name      the name of the Brawler.
     * @return a complete Brawler object or null in case of error.
     */
    private Brawler processImage(File imageFile, String name) {
        try {
            System.out.println("Processing image: " + imageFile.getPath());
            BufferedImage image = ImageIO.read(imageFile);
            if (image == null) {
                System.err.println("Failed to read image");
                return null;
            }

            System.out.println("Extracting stats...");
            int health = extractStat(image, 0.58);
            int attack = extractStat(image, 0.68);
            int superDamage = extractStat(image, 0.73);
            Rarity rarity = extractRarity(image);

            System.out.println("Extracted: HP=" + health + ", ATK=" + attack + ", SUPER=" + superDamage + ", RARITY=" + rarity);
            return new Brawler(0, name.toLowerCase(), health, attack, superDamage, rarity);

        } catch (IOException e) {
            System.err.println("Image reading error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
