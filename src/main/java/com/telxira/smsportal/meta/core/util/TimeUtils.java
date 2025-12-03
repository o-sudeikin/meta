package com.telxira.smsportal.meta.core.util;

import lombok.experimental.UtilityClass;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.TimeZone;

@UtilityClass
public class TimeUtils {

    public static Instant startToInstant(LocalDate date, TimeZone timeZone) {
        return timeZone != null
                ? date.atStartOfDay(timeZone.toZoneId()).toInstant()
                : date.atStartOfDay().toInstant(ZoneId.systemDefault().getRules().getOffset(Instant.now()));
    }

    public static Instant endToInstant(LocalDate date, TimeZone timeZone) {
        return timeZone != null
                ? date.atTime(LocalTime.MAX).atZone(timeZone.toZoneId()).toInstant()
                : date.atTime(LocalTime.MAX).toInstant(ZoneId.systemDefault().getRules().getOffset(Instant.now()));
    }
}
