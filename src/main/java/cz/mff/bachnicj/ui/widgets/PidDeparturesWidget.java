package cz.mff.bachnicj.ui.widgets;

import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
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

    private final Label WidgetNameLabel;
    private ComboBox<String> stopSelectBox;

    public PidDeparturesWidget() {
        this.WidgetNameLabel = new Label("PID Departures Widget");

        this.stopList = observableArrayList(PRESET_STOPS);
        this.stopList.sort(Collator.getInstance(Locale.of("cs", "CZ")));

        //Prep the preset in alpha order
        this. stopSelectBox = new ComboBox<>();
        this. stopSelectBox.getItems().addAll(stopList);
        this. stopSelectBox.setValue(stopList.getFirst());

        //TODO clean style
        this.view = new VBox(WidgetNameLabel, stopSelectBox);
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