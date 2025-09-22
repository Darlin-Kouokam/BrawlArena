package g62415.prj4.BrawlArena.util;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneManager {

    public static final int WIDTH = 1000;
    public static final int HEIGHT = 800;

    private static Stage primaryStage;
    private static Scene scene;

    private SceneManager() {}

    private static void setStage(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Brawl Arena");
        primaryStage.setResizable(false);

        // Gestion de la fermeture si nécessaire
        primaryStage.setOnCloseRequest(event -> {
            System.out.println("Application fermée proprement");
        });
    }

    public static void start() {
        Platform.startup(() -> {
            primaryStage = new Stage();
            setStage(primaryStage);
            switchScene("Menu.fxml");
        });
    }

    public static void switchScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getClassLoader().getResource(fxmlFile));
            Parent root = loader.load();

            if (scene == null) {
                scene = new Scene(root, WIDTH, HEIGHT);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.show();
        } catch (IOException e) {
            System.err.println("Impossible de charger la scène : " + fxmlFile);
            e.printStackTrace();
        }
    }
}
