package cz.mff.bachnicj;

import cz.mff.bachnicj.config.AppConfig;
import javafx.application.Application;

import java.net.http.HttpClient;
import java.time.Duration;

public class Launcher {
    private static AppConfig config;

    private static HttpClient masterClient;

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

    public static void shutdown() {
        if (masterClient != null) {
            masterClient.close();
        }
    }

}
