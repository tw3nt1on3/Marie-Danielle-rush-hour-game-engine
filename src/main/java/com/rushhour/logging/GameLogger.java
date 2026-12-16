package com.rushhour.logging;

import java.io.IOException;
import java.util.logging.*;

/** Writes game events to a local rush-hour.log file and to the console. */
public class GameLogger {
    private final Logger logger = Logger.getLogger("RushHour");

    /** Configures the file logger. */
    public GameLogger() {
        logger.setUseParentHandlers(true);
        try {
            boolean hasFile = false;
            for (Handler h : logger.getHandlers()) if (h instanceof FileHandler) hasFile = true;
            if (!hasFile) {
                FileHandler file = new FileHandler("rush-hour.log", true);
                file.setFormatter(new SimpleFormatter());
                logger.addHandler(file);
            }
        } catch (IOException ex) {
            logger.warning("Could not open log file: " + ex.getMessage());
        }
    }

    /** Records an informational game event. */
    public void info(String message) { logger.info(message); }
    /** Records a warning event. */
    public void warning(String message) { logger.warning(message); }
}
