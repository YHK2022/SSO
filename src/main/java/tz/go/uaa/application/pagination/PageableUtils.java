package tz.go.uaa.application.pagination;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class PageableUtils {

	public static LocalDate parseToLocalDate(String date) {
		return LocalDate.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
	}

	public static LocalDateTime parseDate(String dateTime) {
		try {
            boolean containsT = dateTime.contains("T");
            dateTime = containsT ? dateTime.replace("'", "") : dateTime;
			return LocalDateTime.parse(dateTime);
		} catch (Exception e) {
			try {
				return LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"));
			} catch (Exception ex) {
                try {
                    return LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } catch (Exception exx) {
                    return LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
                }
			}
		}
	}
}
