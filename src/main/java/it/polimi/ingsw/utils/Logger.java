package it.polimi.ingsw.utils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Simple logger utility class for logging messages with different log levels and timestamps.
 */
public class Logger {
    private static final DateTimeFormatter TIME_STAMP_FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    /**
     * Enumeration representing the different log levels, each associated with a specific color for console output.
     */
    public enum LogLevel {
        DEBUG("\u001B[32m"),
        INFO("\u001B[36m"),
        WARN("\u001B[33m"),
        ERROR("\u001B[31m"),
        FATAL("\u001B[35m");

        private final String color;

        /**
         * Constructs a LogLevel with the specified color code for console output.
         *
         * @param color the ANSI color code associated with the log level
         */
        LogLevel(String color) {
            this.color = color;
        }

        /**
         * Returns the ANSI color code associated with this log level for console output.
         *
         * @return the color code as a string
         */
        public String getColor() {
            return color;
        }
    }

    /**
     * Logs a message with the specified log level and a timestamp.
     *
     * @param level   the log level of the message
     * @param message the message to be logged
     */
    public static void log(LogLevel level, String message) {
        String ts = LocalTime.now().format(TIME_STAMP_FMT);
        System.out.printf("[%s] [%s%s%s] %s%n", ts, level.getColor(), level, "\u001B[0m", message);
    }

    /**
     * Logs a debug-level message with a timestamp.
     *
     * @param message the debug message to be logged
     */
    public static void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    /**
     * Logs an info-level message with a timestamp.
     *
     * @param message the info message to be logged
     */
    public static void info(String message) {
        log(LogLevel.INFO, message);
    }

    /**
     * Logs a warning-level message with a timestamp.
     *
     * @param message the warning message to be logged
     */
    public static void warn(String message) {
        log(LogLevel.WARN, message);
    }

    /**
     * Logs an error-level message with a timestamp.
     *
     * @param message the error message to be logged
     */
    public static void error(String message) {
        log(LogLevel.ERROR, message);
    }

    /**
     * Logs a fatal-level message with a timestamp.
     *
     * @param message the fatal message to be logged
     */
    public static void fatal(String message) {
        log(LogLevel.FATAL, message);
    }
}