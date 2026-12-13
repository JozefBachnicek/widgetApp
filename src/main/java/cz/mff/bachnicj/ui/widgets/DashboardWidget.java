package cz.mff.bachnicj.ui.widgets;

import javafx.scene.Node;

public interface DashboardWidget {
    void refresh();
    Node getNode();
    String getName();
    default void onClose(){};
    default void onSecondTick() {}

}
