package cz.mff.bachnicj;


import cz.mff.bachnicj.config.AppConfig;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainWindow extends Application {

    @Override
    public void start(Stage stage){

        AppConfig config = Launcher.getConfig();

        int width = config.sizeX();
        int height = config.sizeY();


        StackPane root = new StackPane(new Label("Window works!"));
        Scene scene = new Scene(root, width, height);

        stage.setTitle("Departures Homepage");
        stage.setScene(scene);
        stage.show();

    }
}
