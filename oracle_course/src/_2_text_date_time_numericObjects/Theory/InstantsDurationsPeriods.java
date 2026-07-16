package _2_text_date_time_numericObjects.Theory;

import java.time.*;

public class InstantsDurationsPeriods {
    public static void main(String[] args){
        Duration twoHours = Duration.ofHours(2);
        System.out.println(twoHours);
        Instant t = Instant.now();
        System.out.println(t);
        // Zoned date and time => new thing
        ZoneId london = ZoneId.of("Europe/London");
        ZoneId la = ZoneId.of("America/Los_Angeles");
        ZoneId casablanca = ZoneId.of("Africa/Casablanca");
        LocalDateTime someTime = LocalDateTime.of(2020, Month.MARCH, 19,22,25);
        ZonedDateTime londonTime = ZonedDateTime.of(someTime,london);
        ZonedDateTime laTime = londonTime.withZoneSameInstant(la);
        ZonedDateTime casaTime = laTime.withZoneSameInstant(casablanca);
        System.out.println("Some time => " + someTime + "\nLondon time => " + londonTime + "\nLa Time => " + laTime +
                "\nCasabalanca Time => " + casaTime);
    }
}
