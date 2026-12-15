package cz.mff.bachnicj.config;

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
    public static AppConfig getAppConfig(String[] args) {
        //Default settings
        int sizeX = 800;
        int sizeY = 600;
        int defaultWindowCount = 4;
        final int minWindowCount = 1;
        final int maxWindowCount = 9;
        int refreshSeconds = 30;
        int defaultTimeout = 10;

        boolean debug = false;

        String golemioAPIKey = System.getenv("GOLEMIO_API_KEY"); // default from OS/IDE environment


        String defaultStop = "Hlavní Nádraží";


        for (int i = 0; i < args.length; i++) {
            String arg = args[i];

            if (arg.equals("--debug")) {
                debug = true;
            }

            if (arg.equals("--sizeX")) {
                try {
                    sizeX = Integer.parseInt(args[++i]);
                    if (sizeX < 1) {
                        throw new NumberFormatException();
                    }
                }
                catch (NumberFormatException e) {
                    System.err.println("Invalid value for parameter --sizeX");
                }
            }

            if (arg.equals("--sizeY")) {
                try {sizeY = Integer.parseInt(args[++i]);
                    if (sizeY < 1) {
                        throw new NumberFormatException();
                    }}
                catch (NumberFormatException e) {
                    System.err.println("Invalid value for parameter --sizeY");
                }
            }

            if (arg.equals("--defaultWindowCount")) {
                try {defaultWindowCount = Integer.parseInt(args[++i]);
                    if (defaultWindowCount < minWindowCount || defaultWindowCount > maxWindowCount) {
                        throw new NumberFormatException();
                    }}
                catch (NumberFormatException e) {
                    System.err.println("Invalid value for parameter --sizeY");
                }
            }

            if (arg.equals("--defaultStop")) {
                try {defaultStop = args[++i];}
                catch (NumberFormatException e) {
                    System.err.println("Invalid value for parameter --defaultStop");
                }
            }

            if (arg.equals("--refreshSeconds")) {
                try {refreshSeconds = Integer.parseInt(args[++i]);
                    if (sizeX < 1) {
                        throw new NumberFormatException();
                    }}
                catch (NumberFormatException e) {
                    System.err.println("Invalid value for parameter --refreshSeconds");
                }
            }
            if (arg.equals("--defaultTimeout")) {
                try {defaultTimeout = Integer.parseInt(args[++i]);}
                catch (NumberFormatException e) {
                    System.err.println("Invalid value for parameter --defaultTimeout");
                }
            }
            if (arg.equals("--help")) {
                printCLIHelp();
            }

            if (arg.equals("--golemioAPI")) {
                try{
                    golemioAPIKey = args[++i];
                }
                catch (Exception e) {
                    System.err.println("Invalid value for parameter --golemioAPI");
                }
            }


            i++;
        }


        return new AppConfig(debug, sizeX, sizeY, defaultWindowCount ,defaultStop, refreshSeconds, defaultTimeout, golemioAPIKey);
    }

    private static void printCLIHelp() {
        System.out.println("TODO CLI HELP"); //TODO
        System.exit(0);
    }
}
