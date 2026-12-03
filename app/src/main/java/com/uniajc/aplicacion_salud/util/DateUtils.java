package com.uniajc.aplicacion_salud.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class DateUtils {

    private static final String ISO_PATTERN = "yyyy-MM-dd";
    private static final String DISPLAY_PATTERN = "dd/MM/yyyy";
    private static final String SHORT_CHART_PATTERN = "dd/MM";

    private DateUtils() {
    }

    public static String todayIso() {
        SimpleDateFormat sdf = new SimpleDateFormat(ISO_PATTERN, Locale.US);
        return sdf.format(new Date());
    }

    public static String utcMillisToIso(long utcMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(utcMillis);
        SimpleDateFormat sdf = new SimpleDateFormat(ISO_PATTERN, Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(cal.getTime());
    }

    public static String isoToDisplay(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) {
            return "";
        }
        try {
            SimpleDateFormat in = new SimpleDateFormat(ISO_PATTERN, Locale.US);
            SimpleDateFormat out = new SimpleDateFormat(DISPLAY_PATTERN, Locale.US);
            Date date = in.parse(isoDate);
            return date != null ? out.format(date) : isoDate;
        } catch (ParseException e) {
            return isoDate;
        }
    }

    public static String isoToShortChart(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) {
            return "";
        }
        try {
            SimpleDateFormat in = new SimpleDateFormat(ISO_PATTERN, Locale.US);
            SimpleDateFormat out = new SimpleDateFormat(SHORT_CHART_PATTERN, Locale.US);
            Date date = in.parse(isoDate);
            return date != null ? out.format(date) : isoDate;
        } catch (ParseException e) {
            return isoDate;
        }
    }

    public static String formatValue(double value) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat("#.##", symbols);
        return df.format(value);
    }
}
