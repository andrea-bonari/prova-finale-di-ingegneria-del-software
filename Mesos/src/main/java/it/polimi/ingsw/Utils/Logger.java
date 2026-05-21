package it.polimi.ingsw.Utils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Logger
{
	private static final DateTimeFormatter TIME_STAMP_FMT=DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

	public enum LogLevel {
		DEBUG("\u001B[32m"),
		INFO("\u001B[36m"),
		WARN("\u001B[33m"),
		ERROR("\u001B[31m"),
		FATAL("\u001B[35m");

		private final String color;

		LogLevel(String color){
			this.color=color;
		}

		public String getColor(){
			return color;
		}
	}

	public static void log(LogLevel level, String message)
	{
		String ts=LocalTime.now().format(TIME_STAMP_FMT);
		System.out.printf("[%s] [%s%s%s] %s%n", ts, level.getColor(), level, "\u001B[0m", message);
	}

	public static void debug(String message) { log(LogLevel.DEBUG, message); }
	public static void info(String message) { log(LogLevel.INFO, message); }
	public static void warn(String message) { log(LogLevel.WARN, message); }
	public static void error(String message) { log(LogLevel.ERROR, message); }
	public static void fatal(String message) { log(LogLevel.FATAL, message); }
}