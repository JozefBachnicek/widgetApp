package cz.mff.bachnicj.ui.widgets;

import cz.mff.bachnicj.Launcher;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class WeatherWidget implements DashboardWidget{
    private final VBox view;

    private final Label headerLabel;
    private final Label httpStatusLabel;

    private final Label forecastLabel;

    //TODO place selection (currently Malostranske Namesti (Prague)).


    private static final URI PRAGUE_WEATHER_URI = URI.create(
            "https://api.open-meteo.com/v1/forecast"
                    + "?latitude=50.0881&longitude=14.4036"
                    + "&timezone=auto"
                    + "&current=temperature_2m,apparent_temperature,relative_humidity_2m,is_day,"
                    + "precipitation,rain,showers,snowfall,weather_code,cloud_cover,"
                    + "pressure_msl,surface_pressure,wind_speed_10m,wind_direction_10m,wind_gusts_10m"
    );

    public WeatherWidget() {
        this.headerLabel = new Label("Weather Widget");
        this.httpStatusLabel = new Label("HTTP Status Label: ");
        this.httpStatusLabel.setVisible(false);

        this.forecastLabel = new Label("Loading weather data...");
        this.forecastLabel.setWrapText(true);

        //TODO clean style
        this.view = new VBox(headerLabel, forecastLabel);

    }

    @Override
    public void refresh(){
        HttpRequest request = HttpRequest.newBuilder().uri(PRAGUE_WEATHER_URI).build();

        HttpClient client = Launcher.getMasterClient();
        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response ->
                {
                    if (response.statusCode() != 200) {
                        Platform.runLater(() -> forecastLabel.setText("API Error: HTTP " + response.statusCode()));
                        return;
                    }

                    //TODO remove the code/ put it into otherS branch
                    String output = "HTTP " + response.statusCode() + ":\n" + response.body();
                    Platform.runLater(() -> this.forecastLabel.setText(output));








                })
                .exceptionally(error -> {
                    Platform.runLater(() -> this.forecastLabel.setText("Request failed: " + error.getMessage()));
                    return null;
                });
    }

    private void updateWindowAfterResponse(WeatherResponse weatherResponse) {

    };

    @Override
    public String getName(){
        return "Weather Widget";
    }

    @Override
    public Node getNode(){
        return view;
    }

}
