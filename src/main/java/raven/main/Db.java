package raven.main;

// One place for the settings that must not be in the code. They come from environment variables.
public class Db {

    public static final String URL = env("XSCAN_DB_URL", "jdbc:mysql://localhost:3306/xscanf");
    public static final String USER = env("XSCAN_DB_USER", "root");
    public static final String PASSWORD = env("XSCAN_DB_PASSWORD", "");

    // The key used by passwordhash. There is no default on purpose.
    public static String secretKey() {
        String key = env("XSCAN_KEY", "");
        if (key.isEmpty()) {
            throw new IllegalStateException("Set the XSCAN_KEY environment variable first");
        }
        return key;
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isEmpty() ? fallback : value;
    }
}
