package cz.mff.bachnicj.ui.widgets;

import cz.mff.bachnicj.Launcher;
import cz.mff.bachnicj.config.AppConfig;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.Collator;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import static javafx.collections.FXCollections.observableArrayList;


public class PidDeparturesWidget implements DashboardWidget{
    private AppConfig config;
    String apiKey;

    private HttpClient golemioClient;
    private static final String BASE_URL = "https://api.golemio.cz/v2/pid/departureboards";

    //Visual stuff------------------------------------------------
    //Preset stops from my history
    private final VBox view;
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

    private Label statusLabel;

    private VBox departureBoard;        //VBox w/ all the departure objects - see createDepartureRow

    private String currentSelectedStop;

    public PidDeparturesWidget() {
        config = Launcher.getConfig();
        apiKey = config.golemioAPIKey();
        golemioClient = Launcher.getMasterClient();

        this.WidgetNameLabel = new Label("PID Departures Widget");

        //Create the combobox, initialize it
        this.stopList = observableArrayList(PRESET_STOPS);
        this.stopList.sort(Collator.getInstance(Locale.of("cs", "CZ")));

        this. stopSelectBox = new ComboBox<>();
        this. stopSelectBox.getItems().addAll(stopList);
        this.currentSelectedStop = stopList.getFirst();
        this. stopSelectBox.setValue(currentSelectedStop);
        this.stopSelectBox.setOnAction(event -> {
            String selectedStop = stopSelectBox.getValue();
            if (selectedStop != null && !selectedStop.equals(this.currentSelectedStop)) {
                this.currentSelectedStop = selectedStop;
                refresh();
            }
        });


        statusLabel = new Label("HTTP/API Status:");
        statusLabel.setVisible(false);
        statusLabel.managedProperty().bind(statusLabel.visibleProperty());

        if (apiKey == null || apiKey.isBlank()) {
            Platform.runLater(() -> {statusLabel.setText("Missing GOLEMIO_API_KEY");
            statusLabel.setVisible(true);
            });
        }

        this.lastUpdateLabel = new Label("Last Update: NaN");
        this.selectionRow = new HBox(stopSelectBox, lastUpdateLabel);

        this.departureBoard = new VBox();  //Empty before refresh

        //TODO clean style
        this.view = new VBox(WidgetNameLabel, selectionRow, statusLabel, departureBoard);
    }

    @Override
    public void refresh() {
        if (apiKey == null || apiKey.isBlank()) {
            showError("Missing GOLEMIO_API_KEY.");
            return;
        }

        String stopName = stopSelectBox.getValue();
        if (stopName == null || stopName.isBlank()) {
            return;
        }

        URI uri = null;
        try {
            uri = createQueryURI(stopName, 8);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("X-Access-Token", apiKey)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpClient client = Launcher.getMasterClient();
        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(this::parseResponse)
                .thenAccept(this::updateUi)
                .exceptionally(this::handleFailure);
    }

    private static URI createQueryURI(String stopName, int limit) throws UnsupportedEncodingException {
        String encodedStop = URLEncoder.encode(stopName, StandardCharsets.UTF_8);

        return URI.create(
                BASE_URL
                + "?names=" + encodedStop
                + "&minutesBefore=0"
                + "&minutesAfter=60"
                + "&limit=" + limit
                + "&preferredTimezone=Europe%2FPrague"
        );
    }

    private DepartureResponse parseResponse(HttpResponse<String> response) {
        if (response.statusCode() != 200) {
            throw new RuntimeException("API Error: HTTP " + response.statusCode());
        }
        return Launcher.getJsonMapper().readValue(response.body(), DepartureResponse.class);
    }

    private Void handleFailure(Throwable error) {
        Throwable cause = error.getCause() != null ? error.getCause() : error;
        showError("Request failed: " + cause.getMessage());
        updateLastUpdateLabel();
        return null;
    }

    private void updateUi(DepartureResponse board) {
        List<DepartureResponse.Departure> departures = board.departures();

        Platform.runLater(() -> {
            departureBoard.getChildren().clear();

            if (departures == null || departures.isEmpty()) {
                statusLabel.setText("No departures found.");
                return;
            }

            statusLabel.setVisible(false);
            for (DepartureResponse.Departure dep : departures) {
                departureBoard.getChildren().add(createDepartureRow(dep));
            }
        });

        updateLastUpdateLabel();
    }

    private HBox createDepartureRow(DepartureResponse.Departure dep) {
        String lineName = dep.route() != null ? dep.route().shortName() : "?";
        String mode = dep.transportMode();
        String headsign = dep.trip() != null ? dep.trip().headsign() : "";
        String platform = (dep.stop() != null && dep.stop().platformCode() != null) ? dep.stop().platformCode() : "";
        String mins = dep.departureTimestamp() != null ? dep.departureTimestamp().minutes() : "?";

        //Structure
        //Line name - Destination - Platform - Time - Dealy
        // Line name


        Label lineNameLabel = new Label(lineName);
        lineNameLabel.setMinWidth(50);
        lineNameLabel.setAlignment(Pos.CENTER);
        lineNameLabel.setStyle(
                "-fx-background-color: " + badgeColor(lineName, mode) + ";" + "-fx-text-fill: white; -fx-font-weight: bold; "
        );

        //Destination
        Label destinationLabel = new Label(headsign);
        destinationLabel.setMaxWidth(Double.MAX_VALUE);
        destinationLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: black; -fx-font-weight: bold;");
        HBox.setHgrow(destinationLabel, Priority.ALWAYS);

        //Platform label
        Label platformLabel = new Label(platform.isBlank() ? "" : "Plat. " + platform);
        platformLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: black;");

        //Time til departure
        String timeText = "0".equals(mins) ? "<1 min" : mins + " min";  //Not handling seconds precision
        Label timeLabel = new Label(timeText);
        timeLabel.setMinWidth(50);
        timeLabel.setAlignment(Pos.CENTER_RIGHT);
        timeLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: black;");


        Label delayLabel = new Label();
        delayLabel.setMinWidth(35);
        delayLabel.setPrefWidth(35);
        delayLabel.setAlignment(Pos.CENTER_RIGHT);
        delayLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #dc2626;");

        if (dep.delay() != null && dep.delay().isAvailable()
                && dep.delay().minutes() != null && dep.delay().minutes() > 0) {
            delayLabel.setText("+" + dep.delay().minutes() + "m");
        }

        HBox row = new HBox(8, lineNameLabel, destinationLabel, platformLabel, timeLabel, delayLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #f8fafc; -fx-padding: 5 8; -fx-background-radius: 5;");

        return row;
    }

    private void updateLastUpdateLabel(){
        String timeText = "Last Update: " + LocalDateTime.now().toLocalTime().withNano(0);
        Platform.runLater(() -> lastUpdateLabel.setText(timeText));
    }

    private String badgeColor(String line, String mode) {
        if ("metro".equals(mode)) {
            return switch (line) {
                case "A" -> "#16a34a";
                case "B" -> "#ca8a04";
                case "C" -> "#dc2626";
                default -> "#475569";
            };
        }
        return switch (mode) {
            case "tram" -> "#b91c1c";
            case "bus", "trolleybus" -> "#1d4ed8";
            case "train" -> "#0f766e";
            default -> "#475569";
        };
    }

    private void showError(String message) {
        Platform.runLater(() -> {
            statusLabel.setText(message);
            statusLabel.setVisible(true);
        });
    }

    @Override
    public void onSecondTick(){
        //TODO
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