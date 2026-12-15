package cz.mff.bachnicj.ui.widgets;

import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.text.Collator;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static javafx.collections.FXCollections.observableArrayList;


public class PidDeparturesWidget implements DashboardWidget{
    private final VBox view;

    //Preset stops from my history
    private static final List<String> PRESET_STOPS = List.of(
            "Malostranské náměstí",
            "Pelc Tyrolka",
            "Nádraží Holešovice",
            "Na Knížecí",
            "Čechův most",
            "Správa sociálního zabezpečení",
            "Anděl",
            "Florenc",
            "Hlavní nádraží",
            "Kuchyňka",
            "Trojská"
    );

    //To save sorted list of stops, allow adding my own (later feature) etc. etc.
    private final ObservableList<String> stopList;

    private final Label WidgetNameLabel;    //Name label

    private HBox selectionRow;              //Combobox + udpate time is here
    private ComboBox<String> stopSelectBox;  //Selector itself
    private Label lastUpdateLabel;          //Time of last update

    private VBox departureBoard;        //VBox w/ all the departure objects - see createDepartureRow

    private String currentSelectedStop;

    public PidDeparturesWidget() {
        this.WidgetNameLabel = new Label("PID Departures Widget");

        //Create the combobox, initialize it
        this.stopList = observableArrayList(PRESET_STOPS);
        this.stopList.sort(Collator.getInstance(Locale.of("cs", "CZ")));

        this. stopSelectBox = new ComboBox<>();
        this. stopSelectBox.getItems().addAll(stopList);
        this.currentSelectedStop = stopList.getFirst();
        this. stopSelectBox.setValue(currentSelectedStop);

        this.lastUpdateLabel = new Label("Last Update: NaN");
        this.selectionRow = new HBox(stopSelectBox, lastUpdateLabel);

        this.departureBoard = new VBox();  //Empty before refresh

        //TODO clean style
        this.view = new VBox(WidgetNameLabel, selectionRow, departureBoard);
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