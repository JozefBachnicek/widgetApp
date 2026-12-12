package cz.mff.bachnicj.ui.widgets;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class PidDeparturesWidget implements DashboardWidget{
    private final StackPane view;

    public PidDeparturesWidget() {
        Label label = new Label("TODO PID departures widget");

        //TODO clean style
        this.view = new StackPane(label);
    }

    @Override
    public void refresh(){
        //Nothing to do here
    }

    @Override
    public String getName(){
        return "PID Departures Widget";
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