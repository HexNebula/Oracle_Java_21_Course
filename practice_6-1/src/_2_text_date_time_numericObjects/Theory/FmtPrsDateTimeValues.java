package _2_text_date_time_numericObjects.Theory;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

/*
 * Formatting and parsing Date and time values
 */
public class FmtPrsDateTimeValues {
    public static void main(String[] args){
        LocalDate date = LocalDate.of(2020, Month.MARCH, 20);
        Locale locale = Locale.of("en", "GB");
        DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("EEEE dd MMM yyyy", locale);
        String result = date.format(dateTimeFormat); // ou bien dateTimeFormat.format(date)
        System.out.println(result); // => Friday 20 03 2020
        /*
         * Paaaarsiiiing time mate
         */
        date = LocalDate.parse("Tuesday 31 Mar 2020",dateTimeFormat);
        locale = locale.of("ar","alg");
        dateTimeFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
                .localizedBy(locale);
        result = dateTimeFormat.format(date);
        System.out.println(result);
    }
}
