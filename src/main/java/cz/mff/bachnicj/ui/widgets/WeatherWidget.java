package cz.mff.bachnicj.ui.widgets;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class WeatherWidget implements DashboardWidget{
    private final StackPane view;

    public WeatherWidget() {
        Label label = new Label("TODO Weather Widget");

        //TODO clean style
        this.view = new StackPane(label);
    }

    @Override
    public void refresh(){
        //Nothing to do here
    }

    @Override
    public String getName(){
        return "Weather Widget";
    }

    @Override
    public Node getNode(){
        return view;
    }

    @Override
    public void onClose() {
        DashboardWidget.super.onClose();
    }


}
