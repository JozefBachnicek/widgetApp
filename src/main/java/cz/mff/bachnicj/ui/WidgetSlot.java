package cz.mff.bachnicj.ui;

import cz.mff.bachnicj.ui.widgets.DashboardWidget;
import cz.mff.bachnicj.ui.widgets.EmptyWidget;
import cz.mff.bachnicj.ui.widgets.WeatherWidget;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class WidgetSlot extends VBox {

    public static final List<String> WIDGET_TYPES = List.of(
            "Empty",
            "PID departures",
            "Shared Bikes - Rekola",
            "Shared Bikes - NextBike",
            "Shared Bikes - All",
            "Weather",
            "Time"
    );

    private final int slotIndex;
    private StackPane contentContainer = new StackPane();
    private DashboardWidget activeWidget;

    private final String DEFAULT_WIDGET_TYPE = "Empty";
    private String widgetType = DEFAULT_WIDGET_TYPE;

    public String getWidgetType(){
        return widgetType;
    }

    public WidgetSlot(int slotIndex) {
        this.slotIndex = slotIndex;

        //Header w/basic info
        Label headerLabel = new Label("Widget Slot " + this.slotIndex);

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
    private void switchWidget(String type) {
        if (this.activeWidget != null) {
            this.activeWidget.onClose();
        }

        this.activeWidget = createWidget(type);

        this.contentContainer.getChildren().setAll(this.activeWidget.getNode());
        this.activeWidget.refresh();
    }


    private DashboardWidget createWidget(String type) {
        return switch (type) {
            case "Empty" -> new EmptyWidget();
            case "Weather" -> new WeatherWidget();
            /* TODO add others
            case "PID departures" -> new PidDeparturesWidget();
            case "Shared Bikes - Rekola" -> new SharedBikesWidget("Rekola");
            case "Shared Bikes - NextBike" -> new SharedBikesWidget("NextBike");
            case "Shared Bikes - All" -> new SharedBikesWidget("All");

            case "Time" -> new TimeWidget(); */
            default -> new EmptyWidget();
        };

    }
}
