package cz.mff.bachnicj;


import cz.mff.bachnicj.config.AppConfig;
import cz.mff.bachnicj.ui.WidgetSlot;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MainWindow extends Application {

    public static final int[] WINDOW_COUNT_OPTIONS = new int[]{1,2,3,4,5,6,7,8,9};
    private static final int GRID_GAP = 8;

    private int currentWindowCount = 4;
    private int width;
    private int height;

    private GridPane grid = new GridPane();
    private List<WidgetSlot> slots = new ArrayList<>();

    private Timeline masterTimeline;
    private int elapsedSeconds;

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

        //start global master timer
        startMasterTimeline(config.refreshSeconds());

        Scene scene = new Scene(root, width, height);
        stage.setTitle("Live Dashboard:");
        stage.setScene(scene);
        stage.show();



        stage.setOnCloseRequest(event -> {
            mainWindowShutdown();

            Launcher.shutdown();
        });
    }

    private void rebuildGridPane(int windowCount) {
        grid.getChildren().clear();
        grid.getColumnConstraints().clear();
        grid.getRowConstraints().clear();

        grid.setHgap(GRID_GAP);
        grid.setVgap(GRID_GAP);
        grid.setPadding(new Insets(GRID_GAP));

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

        while (slots.size() < windowCount) {
            slots.add(new WidgetSlot(slots.size() + 1));
        }


        for (int i = 0; i < windowCount; i++) {
            int col = i % cols;
            int row = i / cols;



            grid.add(slots.get(i), col, row);
        }
    }

    private void startMasterTimeline(int apiRefreshIntervalSeconds) {
        masterTimeline = new Timeline();

        long millisIntoCurrentSecond = LocalTime.now().getNano() / 1_000_000L;
        long delayUntilNextSecond = 1000L - millisIntoCurrentSecond;

        PauseTransition initialAlignment = new PauseTransition(Duration.millis(delayUntilNextSecond));
        initialAlignment.setOnFinished(event -> {
            // Tick immediately on the exact second boundary
            handleMasterTick(apiRefreshIntervalSeconds);

            // Continue ticking every 1000ms locked to that boundary
            masterTimeline = new Timeline(
                    new KeyFrame(Duration.seconds(1), tick -> handleMasterTick(apiRefreshIntervalSeconds))
            );
            masterTimeline.setCycleCount(Animation.INDEFINITE);
            masterTimeline.play();
        });
        initialAlignment.play();
    }

    private void handleMasterTick(int apiRefreshIntervalSeconds) {
        elapsedSeconds++;

        boolean apiRefresh = elapsedSeconds % apiRefreshIntervalSeconds == 0;

        int activeCount = Math.min(currentWindowCount, slots.size());
        for (int i = 0; i < activeCount; i++) {
            WidgetSlot slot = slots.get(i);
            slot.onSecondTick();

            if (apiRefresh) {
                slot.refresh();
            }
        }
    }

    private void mainWindowShutdown(){
        if (masterTimeline != null) {
            masterTimeline.stop();
        }
        for (WidgetSlot slot : slots) {
            slot.onClose();
        }
        Launcher.shutdown();
    }
}
