package rushhour.app;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Sends the logs of all rushhour classes to the file rushhour.log.
 */
public final class LoggingConfig {

    private static Logger root;

    /**
     * Utility class, not instantiable.
     */
    private LoggingConfig() {
    }

    /**
     * Writes all log records of the package to rushhour.log and keeps them off the console.
     */
    public static synchronized void configure() {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tF %1$tT %4$s %3$s: %5$s%6$s%n");
        root = Logger.getLogger("rushhour");
        root.setLevel(Level.ALL);
        root.setUseParentHandlers(false);
        try {
            FileHandler handler = new FileHandler("rushhour.log", false);
            handler.setFormatter(new SimpleFormatter());
            handler.setLevel(Level.ALL);
            root.addHandler(handler);
        } catch (IOException e) {
            root.setUseParentHandlers(true);
            root.log(Level.SEVERE, "Cannot open rushhour.log", e);
        }
    }
}
