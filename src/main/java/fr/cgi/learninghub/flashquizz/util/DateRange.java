// DateRange.java
package fr.cgi.learninghub.flashquizz.util;

import jakarta.ws.rs.BadRequestException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;

public record DateRange(Date start, Date end) {

    public static DateRange parse(String startStr, String endStr) {
        Date start = parseOne(startStr, true, "startDate");
        Date end   = parseOne(endStr, false, "endDate");

        if (start != null && end != null && !start.before(end)) {
            throw new BadRequestException("startDate must be before endDate.");
        }
        return new DateRange(start, end);
    }

    private static Date parseOne(String s, boolean isStart, String paramName) {
        if (s == null || s.isBlank()) return null;

        try {
            return Date.from(Instant.parse(s));
        } catch (DateTimeParseException ignored) {}

        try {
            LocalDate d = LocalDate.parse(s, DateTimeFormatter.ISO_LOCAL_DATE);
            if (isStart) {
                return Date.from(d.atStartOfDay(ZoneOffset.UTC).toInstant());
            } else {
                return Date.from(d.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant());
            }
        } catch (DateTimeParseException ignored) {}

        throw new BadRequestException(
                "Invalid date format for " + paramName + ": " + s +
                        ". Use ISO-8601 (e.g. 2025-09-24T10:15:00Z) or yyyy-MM-dd."
        );
    }
}
