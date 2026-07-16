package _2_text_date_time_numericObjects.Practice.DateAndTime;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        /*
         * Question 1
         */
        // a) et b)
        LocalDate today = LocalDate.now();
        // c)
        System.out.println(today.plusYears(1).getDayOfWeek());
        // d)
        LocalTime teaTime = LocalTime.of(17,30);
        // e)
        Duration timeGap = Duration.between(LocalTime.now(), teaTime);
        // f)
        System.out.println(timeGap.toMinutes());
        System.out.println(timeGap.toHours());
        System.out.println(timeGap.toMinutesPart());
        // g)
        LocalDateTime tomorrowTeaTime = LocalDateTime.of(today.plusDays(1), teaTime);
        System.out.println(tomorrowTeaTime);


        /*
         * Question 2
         */
        // a) et b) et c) et d)
        ZoneId london = ZoneId.of("Europe/London");
        ZoneId katmandu = ZoneId.of("Asia/Katmandu");
        ZonedDateTime londonTime = ZonedDateTime.of(tomorrowTeaTime,london);
        ZonedDateTime katmanduTime = londonTime.withZoneSameInstant(katmandu);
        // System.out.println(katmanduTime.getOffset()); +05:45 UTC/Greenwich

        /*
         * Question 3
         */
        String datePattern = "EEEE, dd 'of' MMM yyyy 'at' H:m z";
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern(datePattern, Locale.UK);
        String timeTxt = dateFormat.format(katmanduTime);
        System.out.println(timeTxt);
    }
}
