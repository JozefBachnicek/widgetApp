package cz.mff.bachnicj;

import cz.mff.bachnicj.config.AppConfig;
import javafx.application.Application;

public class Launcher {
    private static AppConfig config;

    public static void main(String[] args) {

        config = AppConfig.getAppConfig(args);

        Application.launch(MainWindow.class, args);
    }

    public static AppConfig getConfig() {
        return config;
    }
}
