package g62415.prj4.BrawlArena.Controller;

import g62415.prj4.BrawlArena.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

/**
 * Controller for the main menu of the Brawl Arena application.
 * Handles user navigation to other scenes like rules, match history, and team selection.
 */
public class MenuController {

    /** Root layout container for the menu view */
    public StackPane rootPane;

    /** Container for the background image */
    public StackPane backgroundContainer;

    /** Button to navigate to the match history scene */
    public Button btnViewMatches;

    /** Button to navigate to the rules scene */
    public Button btnRules;

    /** Button to navigate to the team selection scene */
    public Button btnPlay;

    /** Container for the game logo */
    public StackPane logoContainer;

    /** Background image for the menu */
    public ImageView backgroundImage;

    /**
     * Initializes the menu controller after FXML loading.
     * Currently empty but can be used for future enhancements.
     */
    @FXML
    private void initialize() {
        // Initialization logic can be added here
    }

    /**
     * Handles logic when the mouse exits a button area.
     * Currently unused but can be implemented for UI effects (e.g., animations).
     *
     * @param event the mouse event triggered by exiting a button
     */
    @FXML
    private void handleButtonExit(MouseEvent event) {
        // Mouse exit logic can be implemented here
    }

    /**
     * Handles the Play button click.
     * Navigates the user to the team selection scene.
     */
    @FXML
    private void handlePlayButton() {
        SceneManager.switchScene("chooseTeam.fxml");
    }

    /**
     * Handles the Rules button click.
     * Navigates the user to the rules scene.
     */
    @FXML
    private void handleRulesButton() {
        SceneManager.switchScene("rules.fxml");
    }

    /**
     * Handles the View Matches button click.
     * Navigates the user to the match history scene.
     */
    @FXML
    private void handleViewMatchesButton() {
        SceneManager.switchScene("matchHistory.fxml");
    }
}
