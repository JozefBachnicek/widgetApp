package cz.mff.bachnicj;


import cz.mff.bachnicj.config.AppConfig;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainWindow extends Application {

    public static final int[] WINDOW_COUNT_OPTIONS = new int[]{1,2,3,4,5,6,7,8,9};

    private int currentWindowCount = 4;
    private int width;
    private int height;

    @Override
    public void start(Stage stage){

        //Load stuff from args/default
        AppConfig config = Launcher.getConfig();

        width = config.sizeX();
        height = config.sizeY();
        currentWindowCount = config.defaultWindowCount();


        //Structure the header

        ComboBox<Integer> windowCountSelector = new ComboBox<>();
        for (int windowCountOption : WINDOW_COUNT_OPTIONS) {
            windowCountSelector.getItems().add(windowCountOption);
        }
        windowCountSelector.setValue(config.defaultWindowCount());

        HBox header = new HBox(new Label("Select number of windows: "), windowCountSelector);

        BorderPane root = new BorderPane(header);
        Scene scene = new Scene(root, width, height);

        stage.setTitle("Live Dashboard:");
        stage.setScene(scene);
        stage.show();

    }
}
