package cz.mff.bachnicj;

import cz.mff.bachnicj.config.AppConfig;
import javafx.application.Application;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.net.http.HttpClient;
import java.time.Duration;

/// Class holding the main function as an entry point. Central authority holding everything globally needed.
///
///
public class Launcher {

    private static AppConfig config;

    private static HttpClient masterClient;

    private static final ObjectMapper json_mapper = JsonMapper.builder().build();

    /// Main function.
    /// @param args Arguments given from commands line (see --help for usage)
    public static void main(String[] args) {

        config = AppConfig.getAppConfig(args);

        masterClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(config.defaultTimeout()))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        if (config.debug()) {
            System.out.println("[DEBUG] HttpClient initialized with config: " + config);
        }
        Application.launch(MainWindow.class, args);
    }

    ///
    /// @return AppConfig config, all the parameters from cmdline.
    public static AppConfig getConfig() {
        return config;
    }

    ///
    /// @return HttpClient at Launcher (to ensure there is not a trillion of them)
    public static HttpClient getMasterClient() {
        return masterClient;
    }

    ///
    /// @return ObjectMapper for parsing JSON (again, to ensure single source of truth for parsing json)
    public static ObjectMapper getJsonMapper() {
        return json_mapper;
    }

    /// Safely shut down the master client
    public static void shutdown() {
        if (masterClient != null) {
            masterClient.close();
        }
    }

}
