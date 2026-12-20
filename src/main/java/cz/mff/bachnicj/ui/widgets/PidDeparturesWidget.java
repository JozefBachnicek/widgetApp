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

/// Implementation of pid departures widget
public class PidDeparturesWidget implements DashboardWidget{
    String apiKey;
    AppConfig config;
    private static final String BASE_URL = "https://api.golemio.cz/v2/pid/departureboards";

    //Visual stuff------------------------------------------------
    //Preset stops from my personal history, todo to create switch/lookup bat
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

    private final ComboBox<String> stopSelectBox;  //Selector itself
    private final Label lastUpdateLabel;          //Time of last update

    private final Label statusLabel;

    private final VBox departureBoard;        //VBox w/ all the departure objects - see createDepartureRow

    private String currentSelectedStop;

    ///Widget constructor + making the visuals
    public PidDeparturesWidget() {
        config = Launcher.getConfig();
        apiKey = config.golemioAPIKey();
        HttpClient golemioClient = Launcher.getMasterClient();

        //Name label
        Label widgetNameLabel = new Label("PID Departures Widget");

        //Create the combobox, initialize it
        //To save sorted list of stops, allow adding my own (later feature) etc. etc.
        ObservableList<String> stopList = observableArrayList(PRESET_STOPS);
        stopList.sort(Collator.getInstance(Locale.of("cs", "CZ")));

        this. stopSelectBox = new ComboBox<>();
        this. stopSelectBox.getItems().addAll(stopList);
        this.currentSelectedStop = config.defaultStop();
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
        //Combobox + udpate time is here
        HBox selectionRow = new HBox(stopSelectBox, lastUpdateLabel);

        this.departureBoard = new VBox();  //Empty before refresh

        //TODO clean style
        this.view = new VBox(widgetNameLabel, selectionRow, statusLabel, departureBoard);
    }

    ///API refresh call management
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
            uri = createQueryURI(stopName, config.defaultTimeout());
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

    /// Creates a query to golemio API for given stop
    /// @param stopName stop name from which data is requested
    /// @param limit limit how much is asked for
    /// @return uri of the address to ask httpclient to request
    /// @throws UnsupportedEncodingException for encoding issues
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

    ///
    /// @param response json file of the response
    /// @return processed response of the json file
    private DepartureResponse parseResponse(HttpResponse<String> response) {
        if (response.statusCode() != 200) {
            throw new RuntimeException("API Error: HTTP " + response.statusCode());
        }
        return Launcher.getJsonMapper().readValue(response.body(), DepartureResponse.class);
    }

    /// Handles the prin of error to user
    /// @param error the error, by which request failed
    /// @return null
    private Void handleFailure(Throwable error) {
        Throwable cause = error.getCause() != null ? error.getCause() : error;
        showError("Request failed: " + cause.getMessage());
        updateLastUpdateLabel();
        return null;
    }

    /// Precesses the departures recieved from json parser, shows it to user
    /// @param board departure board of the responses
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

    ///
    /// @param dep separture of a vehicle, respresented in this object
    /// @return a single Hbox object representing a single vehicle departure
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

    /// Updates the label of last update by current time
    private void updateLastUpdateLabel(){
        String timeText = "Last Update: " + LocalDateTime.now().toLocalTime().withNano(0);
        Platform.runLater(() -> lastUpdateLabel.setText(timeText));
    }

    /// Returns a color based of pids color (ie red for Line C)
    /// @param line number of pid line
    /// @param mode mode of vehcle (bus, metro etc)
    /// @return a string with color code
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