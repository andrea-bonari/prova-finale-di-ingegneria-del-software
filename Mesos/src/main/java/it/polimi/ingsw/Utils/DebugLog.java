package it.polimi.ingsw.Utils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class DebugLog
{
	private static final DateTimeFormatter TIME_STAMP_FMT=DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

	public enum LogLevel {INFO, ERROR, COMMUNICATION}

	public static void log(LogLevel level, String message)
	{
		String ts=LocalTime.now().format(TIME_STAMP_FMT);
		System.out.printf("[%s] [%s] %s%n", ts, level, message);
	}
}
