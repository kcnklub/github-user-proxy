package miller.kyle.github_user_proxy.domain.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Domain service for formatting dates between GitHub's ISO 8601 format and our RFC 1123 API format
 */
@Component
public class DateFormatter {

    private static final Logger logger = LoggerFactory.getLogger(DateFormatter.class);
    private static final DateTimeFormatter RFC_1123_FORMATTER = DateTimeFormatter.RFC_1123_DATE_TIME;

    /**
     * Format ISO 8601 date to RFC 1123 format
     * Example: "2011-01-25T18:44:36Z" -> "Tue, 25 Jan 2011 18:44:36 GMT"
     *
     * @param isoDate ISO 8601 date string
     * @return RFC 1123 formatted date string
     */
    public String toRfc1123(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) {
            return null;
        }

        try {
            ZonedDateTime dateTime = ZonedDateTime.parse(isoDate);
            return dateTime.format(RFC_1123_FORMATTER);
        } catch (Exception e) {
            logger.warn("Failed to parse date: {}, returning as-is", isoDate);
            return isoDate;
        }
    }
}
