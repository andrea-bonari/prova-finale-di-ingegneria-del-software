package it.polimi.ingsw.Utils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Logger
{
	private static final DateTimeFormatter TIME_STAMP_FMT=DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

	public enum LogLevel {
		DEBUG, INFO, WARN, ERROR, FATAL
	}

	public static void log(LogLevel level, String message)
	{
		String ts=LocalTime.now().format(TIME_STAMP_FMT);
		System.out.printf("[%s] [%s] %s%n", ts, level, message);
	}

	public static void debug(String message) { log(LogLevel.DEBUG, message); }
	public static void info(String message) { log(LogLevel.INFO, message); }
	public static void warn(String message) { log(LogLevel.WARN, message); }
	public static void error(String message) { log(LogLevel.ERROR, message); }
	public static void fatal(String message) { log(LogLevel.FATAL, message); }
}
