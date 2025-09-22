package g62415.prj4.BrawlArena.Controller;

import g62415.prj4.BrawlArena.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.*;

/**
 * Controller responsible for managing the team selection screen.
 * Allows users to select two Brawlers and a team name per team.
 * Handles UI updates, input validation, and transitions to the scan phase.
 */
public class TeamSelectionController {

    /** Maximum number of brawler cards per row in the grid. */
    private static final int CARDS_PER_ROW = 5;

    /** Main container for the background UI. */
    @FXML private StackPane backgroundContainer;

    /** Text field to input the team name. */
    @FXML private TextField teamNameField;

    /** Grid to display all available brawler cards. */
    @FXML private GridPane brawlerGrid;

    /** Button to confirm the current team selection. */
    @FXML private Button confirmButton;

    /** Button to return to the previous screen. */
    @FXML private Button backButton;

    /** Slot to display the first selected brawler. */
    @FXML private StackPane brawlerSlot1;

    /** Slot to display the second selected brawler. */
    @FXML private StackPane brawlerSlot2;

    private String selectedBrawler1 = null;
    private String selectedBrawler2 = null;

    private boolean isFirstTeam = true;
    private String team1Name, team2Name;
    private List<String> team1Brawlers, team2Brawlers;

    /** List of all available Brawler names. */
    private final List<String> availableBrawlers = Arrays.asList(
            "8BIT", "AMBER", "ASH", "BARLEY", "BEA", "BIBI", "BO", "BROCK", "BULL", "BUSTER", "CARL",
            "COLT", "CROW", "DARRYL", "EDGAR", "EL PRIMO", "EMZ", "EVE", "FANG", "FRANK", "GENE", "GRIFF",
            "GROM", "JACKY", "JANET", "JESSIE", "LEON", "LOU", "MAX", "MORTIS", "PAM", "PENNY", "PIPER",
            "POCO", "RICO", "ROSA", "SANDY", "SHELLY", "SPIKE", "SPROUT"
    );

    /**
     * Initializes the UI components and populates the grid.
     */
    @FXML
    private void initialize() {
        setupBrawlerGrid();
        setupButtons();
        setupTextFields();
        brawlerSlot1.getChildren().add(createPlaceholderLabel("Not selected"));
        brawlerSlot2.getChildren().add(createPlaceholderLabel("Not selected"));
        brawlerGrid.getStyleClass().add("character-grid-container");
    }

    /**
     * Configures the brawler selection grid with images and names.
     */
    private void setupBrawlerGrid() {
        brawlerGrid.getChildren().clear();
        brawlerGrid.getColumnConstraints().clear();
        brawlerGrid.getRowConstraints().clear();

        ObservableList<String> sortedBrawlers = FXCollections.observableArrayList(availableBrawlers);
        FXCollections.sort(sortedBrawlers);

        for (int i = 0; i < CARDS_PER_ROW; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / CARDS_PER_ROW);
            brawlerGrid.getColumnConstraints().add(column);
        }

        int rowCount = (int) Math.ceil((double) sortedBrawlers.size() / CARDS_PER_ROW);
        int index = 0;

        for (int row = 0; row < rowCount; row++) {
            RowConstraints rowConstraints = new RowConstraints();
            rowConstraints.setMinHeight(320);
            brawlerGrid.getRowConstraints().add(rowConstraints);

            for (int col = 0; col < CARDS_PER_ROW && index < sortedBrawlers.size(); col++) {
                String name = sortedBrawlers.get(index++);
                brawlerGrid.add(createBrawlerCard(name), col, row);
            }
        }
    }

    /**
     * Creates a UI card for a specific Brawler.
     * @param name the Brawler's name
     * @return a StackPane containing the Brawler's image and name
     */
    private StackPane createBrawlerCard(String name) {
        StackPane card = new StackPane();
        card.getStyleClass().add("character-card");
        card.setOnMouseClicked(e -> selectBrawler(name, card));

        try {
            String imagePath = "/images/BrawlersCards/" + name.toUpperCase().replace(" ", "_") + ".png";
            ImageView image = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(imagePath)).toExternalForm()));
            image.setFitHeight(130);
            image.setFitWidth(130);
            image.setPreserveRatio(true);

            Label label = new Label(name);
            label.getStyleClass().add("character-name");

            VBox box = new VBox(image, label);
            box.setAlignment(Pos.CENTER);
            box.setSpacing(2);
            card.getChildren().add(box);
        } catch (Exception e) {
            card.getChildren().add(new Label(name));
        }

        return card;
    }

    /**
     * Handles the logic for selecting or deselecting brawlers.
     * Ensures that only two brawlers are selected at any time.
     */
    private void selectBrawler(String name, StackPane card) {
        if (name.equals(selectedBrawler1)) {
            selectedBrawler1 = null;
            brawlerSlot1.getChildren().setAll(createPlaceholderLabel("Not selected"));
        } else if (name.equals(selectedBrawler2)) {
            selectedBrawler2 = null;
            brawlerSlot2.getChildren().setAll(createPlaceholderLabel("Not selected"));
        } else if (selectedBrawler1 == null) {
            selectedBrawler1 = name;
            updateBrawlerSlot(brawlerSlot1, name);
        } else if (selectedBrawler2 == null) {
            selectedBrawler2 = name;
            updateBrawlerSlot(brawlerSlot2, name);
        } else {
            showError("You can only select 2 brawlers.");
        }

        validateSelections();
    }

    /**
     * Updates a slot with the selected brawler's image and name.
     */
    private void updateBrawlerSlot(StackPane slot, String name) {
        try {
            String imagePath = "/images/BrawlersCards/" + name.toUpperCase().replace(" ", "_") + ".png";
            ImageView image = new ImageView(new Image(Objects.requireNonNull(getClass().getResource(imagePath)).toExternalForm()));
            image.setFitHeight(100);
            image.setFitWidth(100);
            image.setPreserveRatio(true);

            Label label = new Label(name);
            label.getStyleClass().add("character-name");

            VBox box = new VBox(image, label);
            box.setAlignment(Pos.CENTER);
            box.setSpacing(2);

            slot.getChildren().setAll(box);
        } catch (Exception e) {
            slot.getChildren().setAll(new Label(name));
        }
    }

    /**
     * Creates a placeholder label for empty brawler slots.
     */
    private Label createPlaceholderLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #aaaaaa; -fx-font-size: 14px;");
        return label;
    }

    /**
     * Configures confirm and back button behaviors.
     */
    private void setupButtons() {
        confirmButton.setDisable(true);
        confirmButton.setOnAction(e -> confirmTeamSelection());

        if (backButton != null) {
            backButton.setOnAction(e -> goBack());
        }
    }

    /**
     * Adds validation to the team name input field.
     */
    private void setupTextFields() {
        teamNameField.textProperty().addListener((obs, oldVal, newVal) -> validateSelections());
    }

    /**
     * Validates that both brawlers and a team name are selected.
     */
    private void validateSelections() {
        boolean valid = selectedBrawler1 != null && selectedBrawler2 != null &&
                !selectedBrawler1.equals(selectedBrawler2) &&
                teamNameField.getText() != null && !teamNameField.getText().trim().isEmpty();

        confirmButton.setDisable(!valid);
        if (selectedBrawler1 != null && selectedBrawler1.equals(selectedBrawler2)) {
            showError("Both brawlers must be different.");
        }
    }

    /**
     * Confirms the selected team and either switches to the next team or proceeds to scanning.
     */
    private void confirmTeamSelection() {
        String teamName = teamNameField.getText().trim();
        if (selectedBrawler1 == null || selectedBrawler2 == null || selectedBrawler1.equals(selectedBrawler2)) {
            showError("Invalid selection");
            return;
        }

        if (isFirstTeam) {
            team1Name = teamName;
            team1Brawlers = List.of(selectedBrawler1, selectedBrawler2);
            relaunchForSecondTeam();
        } else {
            team2Name = teamName;
            team2Brawlers = List.of(selectedBrawler1, selectedBrawler2);
            goToScan();
        }
    }

    /**
     * Reloads the same screen to allow the user to configure the second team.
     */
    private void relaunchForSecondTeam() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("chooseTeam.fxml"));
            Parent root = loader.load();

            TeamSelectionController controller = loader.getController();
            controller.setFirstTeam(false, team1Name, team1Brawlers);

            Stage stage = (Stage) backgroundContainer.getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 800));
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Unable to restart team selection.");
        }
    }

    /**
     * Transitions to the scan screen, passing along both teams' data.
     */
    private void goToScan() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("scan.fxml"));
            Parent root = loader.load();

            ScanController scanController = loader.getController();
            scanController.setTeamData(team1Name, team2Name, team1Brawlers, team2Brawlers);

            Stage stage = (Stage) backgroundContainer.getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 800));
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Unable to load scan screen: " + e.getMessage());
        }
    }

    /**
     * Navigates back to the main menu screen.
     */
    @FXML
    private void goBack() {
        SceneManager.switchScene("Menu.fxml");
    }

    /**
     * Sets first team configuration for the second team screen.
     */
    public void setFirstTeam(boolean isFirst, String name, List<String> brawlers) {
        this.isFirstTeam = isFirst;
        this.team1Name = name;
        this.team1Brawlers = brawlers;
    }

    /**
     * Displays an error message in an alert dialog.
     */
    private void showError(String msg) {
        showAlert("Error", msg);
    }

    /**
     * Shows a generic alert dialog.
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle(title);
        alert.showAndWait();
    }
}