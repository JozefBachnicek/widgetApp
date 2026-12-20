package cz.mff.bachnicj.config;

/// Record for moving all cmdline parameters as a single object
/// @param debug debug print flag
/// @param sizeX of window
/// @param sizeY of window
/// @param defaultWindowCount
/// @param defaultStop String of a default stop (for pid widget)
/// @param refreshSeconds Time to automatically refresh api apps
/// @param defaultTimeout for http/s querries
/// @param golemioAPIKey to insert own golemio api key
public record AppConfig(
    boolean debug,
    int sizeX,
    int sizeY,
    int defaultWindowCount,
    String defaultStop,

    int refreshSeconds,
    int defaultTimeout,

    String golemioAPIKey
) {
    /// Converts cmdline String[] to config data for the app
    /// @param args list of arguments from cmd
    /// @return AppConfig with all the data
    public static AppConfig getAppConfig(String[] args) {
        //Default settings
        int sizeX = 800;
        int sizeY = 600;
        int defaultWindowCount = 4;
        final int MIN_WINDOW_COUNT = 1;
        final int MAX_WINDOW_COUNT = 9;
        int refreshSeconds = 30;
        int defaultTimeout = 10;

        boolean debug = false;

        String golemioAPIKey = System.getenv("GOLEMIO_API_KEY"); // default from OS/IDE environment

        String defaultStop = "Hlavní nádraží";

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];

            switch (arg) {
                case "--debug" -> debug = true;
                case "--help", "-h" -> printCLIHelp();
                case "--sizeX" -> {
                    if (i + 1 < args.length) {
                        sizeX = parsePositiveInt(args[++i], "--sizeX", sizeX, 1, Integer.MAX_VALUE);
                    } else {
                        System.err.println("Missing value for parameter --sizeX");
                    }
                }
                case "--sizeY" -> {
                    if (i + 1 < args.length) {
                        sizeY = parsePositiveInt(args[++i], "--sizeY", sizeY, 1, Integer.MAX_VALUE);
                    } else {
                        System.err.println("Missing value for parameter --sizeY");
                    }
                }
                case "--defaultWindowCount" -> {
                    if (i + 1 < args.length) {
                        defaultWindowCount = parsePositiveInt(
                                args[++i], "--defaultWindowCount", defaultWindowCount,
                                MIN_WINDOW_COUNT, MAX_WINDOW_COUNT
                        );
                    } else {
                        System.err.println("Missing value for parameter --defaultWindowCount");
                    }
                }
                case "--defaultStop" -> {
                    if (i + 1 < args.length) {
                        defaultStop = args[++i];
                    } else {
                        System.err.println("Missing value for parameter --defaultStop");
                    }
                }
                case "--refreshSeconds" -> {
                    if (i + 1 < args.length) {
                        refreshSeconds = parsePositiveInt(
                                args[++i], "--refreshSeconds", refreshSeconds, 1, Integer.MAX_VALUE
                        );
                    } else {
                        System.err.println("Missing value for parameter --refreshSeconds");
                    }
                }
                case "--defaultTimeout" -> {
                    if (i + 1 < args.length) {
                        defaultTimeout = parsePositiveInt(
                                args[++i], "--defaultTimeout", defaultTimeout, 1, Integer.MAX_VALUE
                        );
                    } else {
                        System.err.println("Missing value for parameter --defaultTimeout");
                    }
                }
                case "--golemioAPI" -> {
                    if (i + 1 < args.length) {
                        golemioAPIKey = args[++i];
                    } else {
                        System.err.println("Missing value for parameter --golemioAPI");
                    }
                }
                default -> System.err.println("Unknown argument: " + arg + " (use --help for usage)");
            }
        }
        return new AppConfig(debug, sizeX, sizeY, defaultWindowCount ,defaultStop, refreshSeconds, defaultTimeout, golemioAPIKey);
    }

    private static int parsePositiveInt(String raw, String flag, int fallback, int min, int max) {
        try {
            int value = Integer.parseInt(raw);
            if (value < min || value > max) {
                System.err.println("Value out of range for " + flag + " (" + min + ".." + max + "): " + raw);
                return fallback;
            }
            return value;
        } catch (NumberFormatException e) {
            System.err.println("Invalid integer value for " + flag + ": " + raw);
            return fallback;
        }
    }

    ///
    /// Prints user instuctions for using the cmdline version.
    private static void printCLIHelp() {
        //TODO check if it correct
        System.out.println("""
                
                Usage: java -jar dashboard.jar [options]

                Options:
                  --help, -h                  Show this help message and exit
                  --debug                     Enable debug logging
                  --sizeX <pixels>            Initial window width (default: 800)
                  --sizeY <pixels>            Initial window height (default: 600)
                  --defaultWindowCount <1-9>  Initial number of widget slots (default: 4)
                  --defaultStop <name>        Default PID stop name (default: "Hlavní nádraží")
                  --refreshSeconds <sec>      API refresh interval in seconds (default: 30)
                  --defaultTimeout <sec>      HTTP request timeout in seconds (default: 10)
                  --golemioAPI <key>          Golemio API key (overrides GOLEMIO_API_KEY env var)
                """);
        System.exit(0);
    }

    ///
    /// @return String with masked api key for debug
    @Override
    public String toString() {
        String maskedKey = (golemioAPIKey == null || golemioAPIKey.isBlank()) ? "<not set>" : "<set>";
        return "AppConfig[debug=" + debug
                + ", sizeX=" + sizeX
                + ", sizeY=" + sizeY
                + ", defaultWindowCount=" + defaultWindowCount
                + ", defaultStop=" + defaultStop
                + ", refreshSeconds=" + refreshSeconds
                + ", defaultTimeout=" + defaultTimeout
                + ", golemioAPIKey=" + maskedKey + "]";
    }
}
