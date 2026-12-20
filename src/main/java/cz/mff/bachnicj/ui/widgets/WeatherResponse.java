package cz.mff.bachnicj.ui.widgets;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/// Record for holding result of open meteo api call
/// @param latitude
/// @param longitude
/// @param elevation
/// @param timezone
/// @param units
/// @param current
@JsonIgnoreProperties(ignoreUnknown = true)
public record WeatherResponse(
        double latitude,
        double longitude,
        double elevation,
        String timezone,
        @JsonProperty("current_units") CurrentUnits units,
        CurrentWeather current
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CurrentUnits(
            @JsonProperty("temperature_2m") String temperature,
            @JsonProperty("apparent_temperature") String apparentTemperature,
            @JsonProperty("relative_humidity_2m") String humidity,
            String precipitation,
            @JsonProperty("cloud_cover") String cloudCover,
            @JsonProperty("pressure_msl") String pressure,
            @JsonProperty("wind_speed_10m") String windSpeed,
            @JsonProperty("wind_direction_10m") String windDirection
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CurrentWeather(
            String time,
            @JsonProperty("temperature_2m") double temperature,
            @JsonProperty("apparent_temperature") double apparentTemperature,
            @JsonProperty("relative_humidity_2m") int humidity,
            @JsonProperty("is_day") int isDay,
            double precipitation,
            double rain,
            double showers,
            double snowfall,
            @JsonProperty("weather_code") int weatherCode,
            @JsonProperty("cloud_cover") int cloudCover,
            @JsonProperty("pressure_msl") double pressureMsl,
            @JsonProperty("surface_pressure") double surfacePressure,
            @JsonProperty("wind_speed_10m") double windSpeed,
            @JsonProperty("wind_direction_10m") int windDirection,
            @JsonProperty("wind_gusts_10m") double windGusts
    ) {}
}