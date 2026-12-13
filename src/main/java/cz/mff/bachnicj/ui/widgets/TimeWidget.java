package cz.mff.bachnicj.ui.widgets;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TimeWidget implements DashboardWidget{
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, d. MMM yyyy");

    private final VBox view;
    private final Label timeLabel;
    private final Label dateLabel;
    private final Timeline clockTimeline;

    public TimeWidget() {
        this.timeLabel = new Label();
        //TODO add styling

        this.dateLabel = new Label();
        //TODO add styling

        this.view = new VBox(6, timeLabel, dateLabel);
        this.view.setAlignment(Pos.CENTER);
        //TODO add styling

        updateClock();

        this.clockTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> updateClock())
        );
        this.clockTimeline.setCycleCount(Animation.INDEFINITE);
        this.clockTimeline.play();
    }

    private void updateClock() {
        timeLabel.setText(LocalTime.now().format(TIME_FORMAT));
        dateLabel.setText(LocalDate.now().format(DATE_FORMAT));
    }

    @Override
    public void refresh(){
        updateClock();
    }

    @Override
    public String getName(){
        return "Time Widget";
    }

    @Override
    public Node getNode(){
        return view;
    }

    @Override
    public void onClose() {
        clockTimeline.stop();
    }


}