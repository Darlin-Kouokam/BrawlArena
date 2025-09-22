package g62415.prj4.BrawlArena.Controller;

import g62415.prj4.BrawlArena.dto.BrawlerDto;
import g62415.prj4.BrawlArena.model.Brawler;
import g62415.prj4.BrawlArena.model.Ocr.OcrService;
import g62415.prj4.BrawlArena.repository.BrawlerDao;
import g62415.prj4.BrawlArena.repository.BrawlerRepository;
import g62415.prj4.BrawlArena.util.DatabaseService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScanController implements Initializable {

    /**
     * Image view for the first Brawler card.
     */
    @FXML private ImageView brawlerImage1;

    /**
     * Image view for the second Brawler card.
     */
    @FXML private ImageView brawlerImage2;

    /**
     * Button to initiate the scan for both Brawlers.
     */
    @FXML private Button btnScan;

    /**
     * Button to continue to the next step after scanning.
     */
    @FXML private Button btnContinue;

    /**
     * Label displaying the status of the first Brawler's scan.
     */
    @FXML private Label brawler1Status;

    /**
     * Label displaying the status of the second Brawler's scan.
     */
    @FXML private Label brawler2Status;

    /**
     * Label showing which team's Brawlers are currently being scanned.
     */
    @FXML private Label titleLabel;

    private String selected1;
    private String selected2;
    private boolean brawler1Scanned = false;
    private boolean brawler2Scanned = false;
    private boolean scanningFirstTeam = true;

    private String team1Name;
    private String team2Name;
    private List<String> team1Brawlers;
    private List<String> team2Brawlers;

    private final List<Brawler> scannedTeam1 = new ArrayList<>();
    private final List<Brawler> scannedTeam2 = new ArrayList<>();

    private final OcrService ocrService = new OcrService();
    private final BrawlerRepository brawlerRepository;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    /**
     * Constructor initializes the database connection and repository for storing scanned Brawlers.
     */
    public ScanController() {
        try {
            Connection connection = DatabaseService.getConnection();
            BrawlerDao dao = new BrawlerDao(connection);
            this.brawlerRepository = new BrawlerRepository(dao);
        } catch (SQLException e) {
            throw new RuntimeException("Database connection error", e);
        }
    }

    /**
     * Initializes the UI and event handlers.
     *
     * @param url not used
     * @param resourceBundle not used
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        btnContinue.setDisable(true);
        btnScan.setOnAction(e -> handleScanBothBrawlers());
        btnContinue.setOnAction(e -> handleContinue());
    }

    /**
     * Sets the names and Brawler selections for both teams.
     *
     * @param team1Name Name of the first team.
     * @param team2Name Name of the second team.
     * @param team1Brawlers List of Brawler names for team 1.
     * @param team2Brawlers List of Brawler names for team 2.
     */
    public void setTeamData(String team1Name, String team2Name, List<String> team1Brawlers, List<String> team2Brawlers) {
        this.team1Name = team1Name;
        this.team2Name = team2Name;
        this.team1Brawlers = team1Brawlers;
        this.team2Brawlers = team2Brawlers;
        setupForCurrentTeam();
    }

    /**
     * Prepares the UI and logic for scanning the current team's Brawlers.
     */
    private void setupForCurrentTeam() {
        brawler1Scanned = false;
        brawler2Scanned = false;
        btnScan.setDisable(false);
        btnContinue.setDisable(true);

        if (scanningFirstTeam) {
            titleLabel.setText("Scan Team: " + team1Name);
            setSelectedBrawlers(team1Brawlers.get(0), team1Brawlers.get(1));
        } else {
            titleLabel.setText("Scan Team: " + team2Name);
            setSelectedBrawlers(team2Brawlers.get(0), team2Brawlers.get(1));
        }

        brawler1Status.setText("Waiting for scan...");
        brawler2Status.setText("Waiting for scan...");
    }

    /**
     * Sets the selected Brawlers for the scan and updates their image previews.
     *
     * @param b1 Name of the first Brawler.
     * @param b2 Name of the second Brawler.
     */
    private void setSelectedBrawlers(String b1, String b2) {
        this.selected1 = b1;
        this.selected2 = b2;

        String imagePath1 = "/images/BrawlersCards/" + b1.toUpperCase().replace(" ", "_") + ".png";
        String imagePath2 = "/images/BrawlersCards/" + b2.toUpperCase().replace(" ", "_") + ".png";

        brawlerImage1.setImage(new Image(getClass().getResourceAsStream(imagePath1)));
        brawlerImage2.setImage(new Image(getClass().getResourceAsStream(imagePath2)));
    }

    /**
     * Initiates the scan process for both selected Brawlers using parallel threads.
     */
    public void handleScanBothBrawlers() {
        btnScan.setDisable(true);
        brawler1Status.setText("Scanning...");
        brawler2Status.setText("Scanning...");

        executor.submit(() -> scanBrawler(selected1, true));
        executor.submit(() -> scanBrawler(selected2, false));
    }

    /**
     * Performs OCR scan on a Brawler card and updates the UI accordingly.
     *
     * @param name Name of the Brawler to scan.
     * @param isFirst True if scanning the first Brawler, false otherwise.
     */
    private void scanBrawler(String name, boolean isFirst) {
        try {
            Brawler b = ocrService.extractBrawlerFromCard(name);
            brawlerRepository.save(new BrawlerDto(0, b.getName(), b.getHealth(), b.getAttackDamage(), b.getSuperDamage(), b.getRarity()));

            Platform.runLater(() -> {
                if (isFirst) {
                    brawler1Status.setText("✔ " + b.getName() + " scanned!");
                    brawler1Scanned = true;
                    if (scanningFirstTeam) scannedTeam1.add(b); else scannedTeam2.add(b);
                } else {
                    brawler2Status.setText("✔ " + b.getName() + " scanned!");
                    brawler2Scanned = true;
                    if (scanningFirstTeam) scannedTeam1.add(b); else scannedTeam2.add(b);
                }
                checkContinue();
            });
        } catch (Exception e) {
            Platform.runLater(() -> {
                if (isFirst) brawler1Status.setText("Error: " + e.getMessage());
                else brawler2Status.setText("Error: " + e.getMessage());
            });
        }
    }

    /**
     * Enables the Continue button if both Brawlers have been scanned.
     */
    private void checkContinue() {
        if (brawler1Scanned && brawler2Scanned) {
            btnContinue.setDisable(false);
        }
    }

    /**
     * Handles the logic for continuing after both Brawlers are scanned.
     * Either proceeds to scan the second team or loads the Arena view.
     */
    public void handleContinue() {
        if (scanningFirstTeam) {
            scanningFirstTeam = false;
            setupForCurrentTeam();
        } else {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("arena.fxml"));
                Parent root = loader.load();
                ArenaController controller = loader.getController();
                controller.setTeams(team1Name, team2Name, scannedTeam1, scannedTeam2);
                Stage stage = (Stage) brawlerImage1.getScene().getWindow();
                stage.setScene(new Scene(root, 1000, 800));
                executor.shutdown();
            } catch (Exception e) {
                showAlert("Error", "Failed to load the arena: " + e.getMessage());
            }
        }
    }

    /**
     * Displays an alert dialog with a given title and message.
     *
     * @param title The title of the alert dialog.
     * @param message The message content of the alert dialog.
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle(title);
        alert.showAndWait();
    }
}