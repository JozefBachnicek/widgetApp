package cz.mff.bachnicj.ui.widgets;

import cz.mff.bachnicj.Launcher;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

///Implementation of the weather widget, implementing the DashboardWidget interface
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

    ///Constructor creating the VBox of data
    public WeatherWidget() {
        this.headerLabel = new Label("Weather Widget");
        this.httpStatusLabel = new Label("HTTP Status Label: ");
        this.httpStatusLabel.setVisible(false);

        this.forecastLabel = new Label("Loading weather data...");
        this.forecastLabel.setWrapText(true);

        //TODO clean style
        this.view = new VBox(headerLabel, forecastLabel);

    }

    ///Api refresh call processing
    @Override
    public void refresh(){
        HttpRequest request = HttpRequest.newBuilder().uri(PRAGUE_WEATHER_URI).build();

        HttpClient client = Launcher.getMasterClient();
        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response ->
                {
                    if (response.statusCode() != 200) {
                        Platform.runLater(() -> {
                            httpStatusLabel.setText("API Error: HTTP " + response.statusCode());
                            httpStatusLabel.setVisible(true);
                        }
                        );
                        return;
                    }

                    Platform.runLater(() -> this.httpStatusLabel.setVisible(false));

                    WeatherResponse data = Launcher.getJsonMapper().readValue(response.body(), WeatherResponse.class);
                    WeatherResponse.CurrentWeather cur = data.current();
                    WeatherResponse.CurrentUnits units = data.units();

                    String headline = String.format("%.1f%s (Feels like %.1f%s); %s",
                            cur.temperature(), units.temperature(),
                            cur.apparentTemperature(), units.apparentTemperature(),
                            describeWeatherCode(cur.weatherCode(), cur.isDay() == 1));


                    String details = String.format("""
                            Humidity: %d%s  |  Cloud cover: %d%s
                            Wind: %.1f %s (gusts %.1f %s) from %d°
                            Pressure: %.1f %s (surface %.1f %s)
                            Precipitation: %.1f %s (rain %.1f, snow %.1f)
                            Updated: %s (%s)
                            """,
                            cur.humidity(), units.humidity(),
                            cur.cloudCover(), units.cloudCover(),
                            cur.windSpeed(), units.windSpeed(),
                            cur.windGusts(), units.windSpeed(),
                            cur.windDirection(),
                            cur.pressureMsl(), units.pressure(),
                            cur.surfacePressure(), units.pressure(),
                            cur.precipitation(), units.precipitation(),
                            cur.rain(), cur.snowfall(),
                            cur.time(), data.timezone()
                    );

                    Platform.runLater(() -> {this.headerLabel.setText(headline);
                        this.forecastLabel.setText(details);
                    });

                })
                .exceptionally(error -> {
                    Platform.runLater(() -> {this.httpStatusLabel.setText("Request failed: " + error.getMessage());
                    httpStatusLabel.setVisible(true);});
                    return null;
                });
    }

    /// Mapping of WMP interpretation code to strings of their respective meanings
    /// @param code WMO Weather interpretation code
    /// @param isDay boolean
    /// @return Text, representing the code
    private static String describeWeatherCode(int code, boolean isDay) {
        return switch (code) {
            case 0 -> isDay ? "Clear sky" : "Clear night";
            case 1 -> "Mainly clear";
            case 2 -> "Partly cloudy";
            case 3 -> "Overcast";
            case 45, 48 -> "Fog";
            case 51, 53, 55 -> "Drizzle";
            case 56, 57 -> "Freezing drizzle";
            case 61, 63, 65 -> "Rain";
            case 66, 67 -> "Freezing rain";
            case 71, 73, 75, 77 -> "Snow";
            case 80, 81, 82 -> "Rain showers";
            case 85 -> "Light snow showers";
            case 86 -> "Heavy snow showers";
            case 95 -> "Thunderstorm";
            case 96, 99 -> "Thunderstorm with hail";
            default -> "Code " + code;
        };
    }

    /// Returns the widget name
    /// @return widget name
    @Override
    public String getName(){
        return "Weather Widget";
    }

    ///
    /// @return Node object to view at MainWindow Stage object
    @Override
    public Node getNode(){
        return view;
    }

}
