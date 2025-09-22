package g62415.prj4.BrawlArena.Controller;

import g62415.prj4.BrawlArena.model.*;
import g62415.prj4.BrawlArena.model.Ocr.OcrService;
import g62415.prj4.BrawlArena.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import net.sourceforge.tess4j.TesseractException;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.net.URL;
import java.util.List;

/**
 * Controller for the Arena view in BrawlArena.
 * <p>
 * Manages the game flow, user inputs (attacks, defenses, brawler switching),
 * and updates the view accordingly using FXML-injected UI elements.
 * </p>
 */
public class ArenaController implements PropertyChangeListener {

    @FXML public Button btnChangeBrawler1;
    @FXML public Button btnChangeBrawler2;
    @FXML private Button btnAttack1;
    @FXML private Button btnAttack2;
    @FXML private Button btnDefend1;
    @FXML private Button btnDefend2;
    @FXML private ProgressBar player1HealthBar;
    @FXML private ProgressBar player2HealthBar;
    @FXML private Label player1HealthLabel;
    @FXML private Label player2HealthLabel;
    @FXML private ImageView p1Brawlers;
    @FXML private ImageView p2Brawlers;
    @FXML private Label labelBrawlersGauche;
    @FXML public Label labelBrawlersDroite;

    private Game game;
    private boolean isInitialized = false;
    private boolean isPlayerOneTurn = true;
    private boolean isAttackPhase = true;
    private boolean isGameOver = false;

    /**
     * Initializes the arena state when the FXML view is loaded.
     */
    @FXML
    public void initialize() {
        if (isInitialized) {
            resetGameState();
        }
    }

    /**
     * Sets up the game with two teams and their brawlers extracted from images using OCR.
     *
     * @param team1Name      name of team 1
     * @param team2Name      name of team 2
     * @param team1Brawlers  list of image paths for team 1's brawlers
     * @param team2Brawlers  list of image paths for team 2's brawlers
     */
    public void setTeams(String team1Name, String team2Name, List<Brawler> team1Brawlers, List<Brawler> team2Brawlers) {
        Brawler b1 = team1Brawlers.get(0);
        Brawler b2 = team1Brawlers.get(1);
        Brawler b3 = team2Brawlers.get(0);
        Brawler b4 = team2Brawlers.get(1);

        this.game = new Game();
        game.createMatch(team1Name, team2Name, b1, b2, b3, b4);
        game.determineFirstTeam();

        labelBrawlersGauche.setText(game.getFirstTeam().getActiveBrawlers().getName());
        labelBrawlersDroite.setText(game.getSecondTeam().getActiveBrawlers().getName());

        updateHealthBars();
        updateBrawlerImages(
                game.getFirstTeam().getActiveBrawlers().getName(),
                game.getSecondTeam().getActiveBrawlers().getName()
        );
        isInitialized = true;
        resetGameState();
    }

    private void resetGameState() {
        isPlayerOneTurn = true;
        isAttackPhase = true;
        isGameOver = false;
        updateButtonStates();
    }

    private void updateHealthBars() {
        Brawler b1 = game.getFirstTeam().getActiveBrawlers();
        Brawler b2 = game.getSecondTeam().getActiveBrawlers();

        player1HealthBar.setProgress((double) b1.getHealth() / b1.getMaxHealth());
        player2HealthBar.setProgress((double) b2.getHealth() / b2.getMaxHealth());

        player1HealthLabel.setText(b1.getHealth() + " / " + b1.getMaxHealth());
        player2HealthLabel.setText(b2.getHealth() + " / " + b2.getMaxHealth());
    }

    private void updateBrawlerImages(String name1, String name2) {
        String image1 = "/images/brawler_fullbody/" + name1.toLowerCase() + ".png";
        String image2 = "/images/brawler_fullbody/" + name2.toLowerCase() + ".png";

        URL resource1 = getClass().getResource(image1);
        URL resource2 = getClass().getResource(image2);

        if (resource1 != null) p1Brawlers.setImage(new Image(resource1.toExternalForm()));
        if (resource2 != null) p2Brawlers.setImage(new Image(resource2.toExternalForm()));
    }

    private void updateButtonStates() {
        if (isGameOver) {
            btnAttack1.setDisable(true);
            btnAttack2.setDisable(true);
            btnDefend1.setDisable(true);
            btnDefend2.setDisable(true);
            btnChangeBrawler1.setDisable(true);
            btnChangeBrawler2.setDisable(true);
            return;
        }

        btnAttack1.setDisable(!isPlayerOneTurn || !isAttackPhase);
        btnAttack2.setDisable(isPlayerOneTurn || !isAttackPhase);
        btnDefend1.setDisable(isPlayerOneTurn || isAttackPhase);
        btnDefend2.setDisable(!isPlayerOneTurn || isAttackPhase);

        btnChangeBrawler1.setDisable(!isPlayerOneTurn || !isAttackPhase);
        btnChangeBrawler2.setDisable(isPlayerOneTurn || !isAttackPhase);
    }

    private void checkWinner() {
        if (game.isBattleOver()) {
            isGameOver = true;
            Team winner = game.getWinner();
            updateButtonStates();

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/victoire.fxml"));
                Parent root = loader.load();
                VictoireController controller = loader.getController();
                controller.setWinnerName(winner.getName());

                Scene scene = new Scene(root);
                Stage stage = new Stage();
                stage.setTitle("Victory!");
                stage.setScene(scene);
                stage.show();

                btnAttack1.getScene().getWindow().hide();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private int getRandomGuessAtack() {
        return (int) (Math.random() * 20);
    }

    private int getRandomGuessDefense() {
        return (int) (Math.random() * 10);
    }

    /**
     * Handles attack by player 1.
     */
    public void handleAttack1() {
        if (isGameOver || !isPlayerOneTurn || !isAttackPhase) return;
        if (!game.getSecondTeam().getActiveBrawlers().isAlive()) {
            checkAndReplaceKOBrawlers();
            if (!game.getSecondTeam().getActiveBrawlers().isAlive()) {
                checkWinner();
                return;
            }
        }
        game.executeAttack(
                game.getFirstTeam().getActiveBrawlers(),
                game.getSecondTeam().getActiveBrawlers(),
                getRandomGuessAtack()
        );
        isAttackPhase = false;
        updateHealthBars();
        checkAndReplaceKOBrawlers();
        checkWinner();
        updateButtonStates();
    }

    /**
     * Handles attack by player 2.
     */
    public void handleAttack2() {
        if (isGameOver || isPlayerOneTurn || !isAttackPhase) return;
        if (!game.getFirstTeam().getActiveBrawlers().isAlive()) {
            checkAndReplaceKOBrawlers();
            if (!game.getFirstTeam().getActiveBrawlers().isAlive()) {
                checkWinner();
                return;
            }
        }
        game.executeAttack(
                game.getSecondTeam().getActiveBrawlers(),
                game.getFirstTeam().getActiveBrawlers(),
                getRandomGuessAtack()
        );
        isAttackPhase = false;
        updateHealthBars();
        checkAndReplaceKOBrawlers();
        checkWinner();
        updateButtonStates();
    }

    /**
     * Handles defense by player 1.
     */
    public void handleDefend1() {
        if (isGameOver || isPlayerOneTurn || isAttackPhase) return;
        game.executeDefense(game.getFirstTeam().getActiveBrawlers(), getRandomGuessDefense());
        checkAndReplaceKOBrawlers();
        isAttackPhase = true;
        isPlayerOneTurn = true;
        updateHealthBars();
        checkWinner();
        updateButtonStates();
    }

    /**
     * Handles defense by player 2.
     */
    public void handleDefend2() {
        if (isGameOver || !isPlayerOneTurn || isAttackPhase) return;
        game.executeDefense(game.getSecondTeam().getActiveBrawlers(), getRandomGuessDefense());
        checkAndReplaceKOBrawlers();
        isAttackPhase = true;
        isPlayerOneTurn = false;
        updateHealthBars();
        checkWinner();
        updateButtonStates();
    }

    /**
     * Handles brawler change for team 1.
     */
    public void handleChangeBrawlerGauche() {
        if (isGameOver || !isPlayerOneTurn || !isAttackPhase) return;
        game.executeChangeBrawlerT1();
        labelBrawlersGauche.setText(game.getFirstTeam().getActiveBrawlers().getName());
        updateHealthBars();
        updateBrawlerImages(
                game.getFirstTeam().getActiveBrawlers().getName(),
                game.getSecondTeam().getActiveBrawlers().getName()
        );
        updateButtonStates();
    }

    /**
     * Handles brawler change for team 2.
     */
    public void handleChangeBrawlerDroite() {
        if (isGameOver || isPlayerOneTurn || !isAttackPhase) return;
        game.executeChangeBrawlerT2();
        labelBrawlersDroite.setText(game.getSecondTeam().getActiveBrawlers().getName());
        updateHealthBars();
        updateBrawlerImages(
                game.getFirstTeam().getActiveBrawlers().getName(),
                game.getSecondTeam().getActiveBrawlers().getName()
        );
        updateButtonStates();
    }

    private void checkAndReplaceKOBrawlers() {
        if (!game.getFirstTeam().getActiveBrawlers().isAlive() && game.getFirstTeam().hasAnotherBrawler()) {
            game.executeChangeBrawlerT1();
            labelBrawlersGauche.setText(game.getFirstTeam().getActiveBrawlers().getName());
            updateBrawlerImages(
                    game.getFirstTeam().getActiveBrawlers().getName(),
                    game.getSecondTeam().getActiveBrawlers().getName()
            );
        }

        if (!game.getSecondTeam().getActiveBrawlers().isAlive() && game.getSecondTeam().hasAnotherBrawler()) {
            game.executeChangeBrawlerT2();
            labelBrawlersDroite.setText(game.getSecondTeam().getActiveBrawlers().getName());
            updateBrawlerImages(
                    game.getFirstTeam().getActiveBrawlers().getName(),
                    game.getSecondTeam().getActiveBrawlers().getName()
            );
        }
    }

    /**
     * Quits the application.
     */
    public void handleQuit() {
        System.exit(0);
    }

    /**
     * Reacts to property changes from the model (e.g., health, game over, winner).
     *
     * @param evt the property change event
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case "brawlerHealthChanged" -> {
                updateHealthBars();
                checkAndReplaceKOBrawlers();
            }
            case "gameOver" -> {
                isGameOver = true;
                updateButtonStates();
            }
            case "winner" -> {
                Team winner = (Team) evt.getNewValue();
                SceneManager.switchScene("victoire.fxml");
            }
        }
    }
}
