package _2_text_date_time_numericObjects.Theory;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.Month;
import java.util.Locale;
import java.util.ResourceBundle;

public class LocalizableResources {
    public static void main(String[] args){
        Locale locale = Locale.of("fr","FR");
        ResourceBundle bundle = ResourceBundle.getBundle("text_date_time_numericObjects.resources.messages",locale);
        String helloPattern = bundle.getString("hello");
        System.out.println(helloPattern); // prints => Bonjour {0} , It's not formatted

        /*
         * Formatting tiiiiime my G
         */

        locale = Locale.of("en", "GB");
        bundle = ResourceBundle.getBundle("text_date_time_numericObjects.resources.messages",locale);
        String pattern = bundle.getString("product");

        String name = "Apple";
        BigDecimal price = BigDecimal.valueOf(2.99);
        int quantity = 100;
        LocalDate bestBefore = LocalDate.of(2024, Month.MARCH, 31);

        String result = MessageFormat.format(pattern,
                                                    name, price, quantity, bestBefore);
        System.out.println(result);

    }
}
