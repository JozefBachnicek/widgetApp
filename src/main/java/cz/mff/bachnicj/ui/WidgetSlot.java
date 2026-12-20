package cz.mff.bachnicj.ui;

import cz.mff.bachnicj.ui.widgets.*;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

/// Class filling the grid pane, getting the exact widget from its code (i.e. connecting piece between the grid and each of the widgts by themselves)
public class WidgetSlot extends VBox {

    public static final List<String> WIDGET_TYPES = List.of(
            "Empty",
            "PID departures",
            "Weather",
            "Time"
            //TODO add shared bikes later
    );

    private final StackPane contentContainer = new StackPane();
    private DashboardWidget activeWidget;

    private final String DEFAULT_WIDGET_TYPE = "Empty";
    private String widgetType = DEFAULT_WIDGET_TYPE;

    public String getWidgetType(){
        return widgetType;
    }

    /// Constructor of each widget slot (calling for specific stuff inside)
    /// @param slotIndex  Index in the grid itself
    public WidgetSlot(int slotIndex) {

        //Header w/basic info
        Label headerLabel = new Label("Widget Slot " + slotIndex);

        ComboBox<String> widgetTypeSelector = new ComboBox<>();
        widgetTypeSelector.getItems().addAll(WIDGET_TYPES);
        widgetTypeSelector.setValue(this.widgetType);

        widgetTypeSelector.setOnAction(event -> {
            String selectedType = widgetTypeSelector.getValue();
            if (selectedType != null && !selectedType.equals(this.widgetType)) {
                this.widgetType = selectedType;
                switchWidget(this.widgetType);
            }
        });

        HBox slotHeader = new HBox(8, headerLabel, widgetTypeSelector);
        VBox.setVgrow(this.contentContainer, Priority.ALWAYS);

        getChildren().addAll(slotHeader, this.contentContainer);

        switchWidget(this.widgetType);

    }

    /// Handles the transition from old to new widget after a switch is requested
    /// @param type Name of the new widget.
    private void switchWidget(String type) {
        if (this.activeWidget != null) {
            this.activeWidget.onClose();
        }

        this.activeWidget = createWidget(type);

        this.contentContainer.getChildren().setAll(this.activeWidget.getNode());
        this.activeWidget.refresh();
    }

    /// Creates a new widget using other classes.
    /// @param type Name of widget to be created
    /// @return A concrete widget with this interface
    private DashboardWidget createWidget(String type) {
        return switch (type) {
            case "Empty" -> new EmptyWidget();
            case "Weather" -> new WeatherWidget();
            case "Time" -> new TimeWidget();
            case "PID departures" -> new PidDeparturesWidget();
            /* TODO later
            case "Shared Bikes - Rekola" -> new SharedBikesWidget("Rekola");
            case "Shared Bikes - NextBike" -> new SharedBikesWidget("NextBike");
            case "Shared Bikes - All" -> new SharedBikesWidget("All");

            */
            default -> new EmptyWidget();
        };

    }


    ///Delegates second tick to the widget currently in use
    public void onSecondTick() {
        if (this.activeWidget != null) {
            this.activeWidget.onSecondTick();
        }
    }

    ///Delegates api refresh tick to the widget currently in use
    public void refresh() {
        if (this.activeWidget != null) {
            this.activeWidget.refresh();
        }
    }

    ///Delegates closing call to the widget currently in use
    public void onClose() {
        if (activeWidget != null) {
            activeWidget.onClose();
        }
    }
}
