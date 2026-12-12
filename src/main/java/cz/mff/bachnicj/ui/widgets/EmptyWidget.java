package cz.mff.bachnicj.ui.widgets;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class EmptyWidget implements DashboardWidget {
    private final StackPane view;

    public EmptyWidget() {
        Label label = new Label("An empty widget. Select new from dropdown above");

        //TODO clean style

        this.view = new StackPane(label);
    }

    @Override
    public void refresh(){
        //Nothing to do here
    }

    @Override
    public String getName(){
        return "Empty";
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
