package cz.mff.bachnicj.ui.widgets;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.List;

public record DepartureResponse(
        List<StopInfo> stops,
        List<Departure> departures
) {
    public record StopInfo(
            @JsonProperty("stop_id") String stopId,
            @JsonProperty("stop_name") String stopName,
            @JsonProperty("platform_code") String platformCode
    ) {}

    public record Departure(
            @JsonProperty("departure_timestamp") DepartureTimestamp departureTimestamp,
            Delay delay,
            Route route,
            StopRef stop,
            Trip trip
    ) {
        public String transportMode() {
            if (route == null) return "unknown";
            return switch (route.type()) {
                case 0 -> "tram";
                case 1 -> "metro";
                case 2 -> "train";
                case 3 -> "bus";
                case 4 -> "ferry";
                case 11 -> "trolleybus";
                default -> "other";
            };
        }
    }

    public record DepartureTimestamp(
            OffsetDateTime predicted,
            OffsetDateTime scheduled,
            String minutes
    ) {}

    public record Delay(
            @JsonProperty("is_available") boolean isAvailable,
            Integer minutes,
            Integer seconds
    ) {}

    public record Route(
            @JsonProperty("short_name") String shortName,
            int type,
            @JsonProperty("is_night") boolean isNight
    ) {}

    public record StopRef(
            String id,
            @JsonProperty("platform_code") String platformCode
    ) {}

    public record Trip(
            String id,
            String headsign,
            @JsonProperty("is_wheelchair_accessible") boolean isWheelchairAccessible,
            @JsonProperty("is_canceled") boolean isCanceled
    ) {}
}