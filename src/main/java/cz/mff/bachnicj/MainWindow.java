package cz.mff.bachnicj;


import cz.mff.bachnicj.config.AppConfig;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainWindow extends Application {

    public static final int[] WINDOW_COUNT_OPTIONS = new int[]{1,2,3,4,5,6,7,8,9};

    private int currentWindowCount = 4;
    private int width;
    private int height;

    private GridPane grid = new GridPane();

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
        windowCountSelector.setValue(currentWindowCount);
        windowCountSelector.setOnAction(event -> {
            currentWindowCount = windowCountSelector.getValue();
            rebuildGridPane(currentWindowCount);
        });
        //Initial grid fill
        rebuildGridPane(currentWindowCount);

        HBox header = new HBox(new Label("Select number of windows: "), windowCountSelector);

        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(grid);

        Scene scene = new Scene(root, width, height);
        stage.setTitle("Live Dashboard:");
        stage.setScene(scene);
        stage.show();


    }

    private void rebuildGridPane(int windowCount) {
        grid.getChildren().clear();
        grid.getColumnConstraints().clear();
        grid.getRowConstraints().clear();

        //TODO fix constants
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(8));

        int cols = (int) Math.ceil(Math.sqrt(windowCount));
        int rows = (int) Math.ceil((double) windowCount / cols);

        for (int c = 0; c < cols; c++) {
            ColumnConstraints colConst = new ColumnConstraints();
            colConst.setPercentWidth(100.0 / cols);
            grid.getColumnConstraints().add(colConst);
        }

        for (int r = 0; r < rows; r++) {
            RowConstraints rowConst = new RowConstraints();
            rowConst.setPercentHeight(100.0 / rows);
            grid.getRowConstraints().add(rowConst);
        }

        for (int i = 0; i < windowCount; i++) {
            int col = i % cols;
            int row = i / cols;

            StackPane cell = new StackPane(new Label("Window #" + (i + 1)));
            cell.setStyle("-fx-background-color: #dbeafe; -fx-border-color: #3b82f6; -fx-border-width: 2;");

            grid.add(cell, col, row);
        }
    }
}
