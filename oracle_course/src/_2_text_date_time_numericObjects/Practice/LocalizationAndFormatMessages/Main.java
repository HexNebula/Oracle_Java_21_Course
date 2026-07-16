package _2_text_date_time_numericObjects.Practice.LocalizationAndFormatMessages;

import java.text.MessageFormat;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ResourceBundle;

public class Main {
    public static void main(String[] args) {
        /*
         * Question 1
         */
        Locale locale = Locale.of("en", "GB");

        // a), b), c) et d)
        ResourceBundle msg = ResourceBundle.getBundle("text_date_time_numericObjects.Practice.resources.messages", locale);
        String pattern = msg.getString("offer");
        System.out.println(pattern);
        String formattedTxt = MessageFormat.format(pattern, new Object[]{"Tea", "1,73 €", "6,5 %", "Tuesday, 23 of Jun 2026 at 22:15 NPT"});
        System.out.println(formattedTxt);


        /*
         * Question 2
         */
        // a) ... e)
        locale = Locale.of("es", "MX");
        msg = ResourceBundle.getBundle("text_date_time_numericObjects.Practice.resources.messages", locale);
        String datePattern = msg.getString("dateFormat");
        String offerPattern = msg.getString("offer");
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(locale);
        NumberFormat percentFormat = NumberFormat.getPercentInstance(locale);
        percentFormat.setMaximumFractionDigits(2);
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern(datePattern,locale);
        // i)
        String teaTxt = "Té";
        String priceTxt = currencyFormat.format(0.02); // TODO: this is just overwhelming since i need to use some variables from other files, so i won't complete this

    }
}
