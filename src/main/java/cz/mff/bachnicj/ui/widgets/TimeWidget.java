package cz.mff.bachnicj.ui.widgets;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

///Class handling the Time Widget, implementing DashboardWidget interface
public class TimeWidget implements DashboardWidget{
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, d. MMM yyyy");

    private final VBox view;
    private final Label timeLabel;
    private final Label dateLabel;

    ///Constructor creating the visuals, w/ init update clock
    public TimeWidget() {
        this.timeLabel = new Label();
        //TODO add styling

        this.dateLabel = new Label();
        //TODO add styling

        this.view = new VBox(6, timeLabel, dateLabel);
        this.view.setAlignment(Pos.CENTER);
        //TODO add styling

        updateClock();
    }

    /// Updates the UI time
    private void updateClock() {
        timeLabel.setText(LocalTime.now().format(TIME_FORMAT));
        dateLabel.setText(LocalDate.now().format(DATE_FORMAT));
    }

    ///Nothing to do at api refresh time
    @Override
    public void refresh(){

    }

    ///Call the update after second tick from master clock
    @Override
    public void onSecondTick(){
        updateClock();
    }

    ///
    /// @return Name of widget
    @Override
    public String getName(){
        return "Time Widget";
    }

    ///
    /// @return Node object of the visual to be passed to main window and its Stage
    @Override
    public Node getNode(){
        return view;
    }

}