package g62415.prj4.BrawlArena.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class VictoireController {

    @FXML private Label victoryLabel;

    public void setWinnerName(String teamName) {
        victoryLabel.setText("Victoire de l'équipe " + teamName + " !");
    }

    @FXML
    public void handleEnd() {
        System.exit(0);
    }

}
