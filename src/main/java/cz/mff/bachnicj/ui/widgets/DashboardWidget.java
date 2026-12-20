package cz.mff.bachnicj.ui.widgets;

import javafx.scene.Node;

///Interface for all widgets
public interface DashboardWidget {
    void refresh();
    Node getNode();
    String getName();
    default void onClose(){};
    default void onSecondTick() {}

}
