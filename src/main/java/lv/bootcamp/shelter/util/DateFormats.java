package lv.bootcamp.shelter.util;

import java.time.format.DateTimeFormatter;

public final class DateFormats {
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static final DateTimeFormatter FILE_TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("dd_MM_yyyy_HH_mm");

    private DateFormats() {
    }
}
