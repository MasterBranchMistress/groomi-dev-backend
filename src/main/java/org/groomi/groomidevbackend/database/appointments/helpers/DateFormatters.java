package org.groomi.groomidevbackend.database.appointments.helpers;

import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
public class DateFormatters {
    public DateTimeFormatter APPOINTMENT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
}
