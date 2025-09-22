package g62415.prj4.BrawlArena.Controller;

import g62415.prj4.BrawlArena.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;

/**
 * Controller for the game rules page.
 * Manages the entrance animation for the rule sections and navigation back to the main menu.
 */
public class RulesController {

    /** Background image for the rules page */
    public ImageView backgroundImage;

    /** Root container for the rules scene */
    @FXML
    private AnchorPane rootPane;

    /**
     * Called automatically after the FXML view is loaded.
     * Currently empty, but can trigger animations or setup logic for rule sections.
     */
    @FXML
    private void initialize() {
        // Initialization logic for rules screen
    }

    /**
     * Navigates back to the main menu screen.
     * If an error occurs during scene loading, it will be logged in the console.
     */
    @FXML
    private void goBack() {
        SceneManager.switchScene("Menu.fxml");
    }
}
