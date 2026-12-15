package cz.mff.bachnicj;

import cz.mff.bachnicj.config.AppConfig;
import javafx.application.Application;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.net.http.HttpClient;
import java.time.Duration;

public class Launcher {
    private static AppConfig config;

    private static HttpClient masterClient;

    private static final ObjectMapper json_mapper = JsonMapper.builder().build();

    public static void main(String[] args) {

        config = AppConfig.getAppConfig(args);


        masterClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        if (config.debug()) {
            System.out.println("[DEBUG] HttpClient initialized with config: " + config);
        }
        Application.launch(MainWindow.class, args);
    }

    public static AppConfig getConfig() {
        return config;
    }

    public static HttpClient getMasterClient() {
        return masterClient;
    }

    public static ObjectMapper getJsonMapper() {
        return json_mapper;
    }

    public static void shutdown() {
        if (masterClient != null) {
            masterClient.close();
        }
    }

}
