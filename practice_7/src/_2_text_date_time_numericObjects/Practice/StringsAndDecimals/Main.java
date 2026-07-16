package _2_text_date_time_numericObjects.Practice.StringsAndDecimals;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        String teaTxt = "Tea";
        String b = "Tea";
        // System.out.println(teaTxt==b); //True, string pool intern
        String c = new String("Tea");
        System.out.println(c == b); //false
        c.intern();
        System.out.println(c == teaTxt); // false, since Strings are immutable, then c hasn't changed
        String d = c.intern();
        System.out.println(d == teaTxt); // true


        /*
         * Question 3
         */

        // a)
        c = teaTxt + ' ' + b;
        // b)
        System.out.println(c.lastIndexOf('T')); // or indexOf('T',1), cuz the first T is on index 0
        // c)
        System.out.println(c.charAt(c.length()-1)); // Last char on c
        // d)
        c = c.toUpperCase();
        // e)
        System.out.println(c.substring(c.lastIndexOf('T'),c.lastIndexOf('T')+2));


        /*
         * Question 4
         */

        String p1 = """
                    product 101
                  "Hot Tea"
                      price 1.99""";
        System.out.println("p1 = \n" + p1);


        /*
         * Question 5
         */

        StringBuilder txt = new StringBuilder(c);
        System.out.println("txt length = " + txt.length());
        System.out.println("txt capacity = " + txt.capacity());
        // c)
        txt.replace(0,3, "What is the price of");
        // d)
        System.out.println("txt length = " + txt.length());
        System.out.println("txt capacity = " + txt.capacity());


        /*
         * Question 6
         */

        // a)
        String p2 = "product: %d, %s, price: %2.2f";
        p2 = p2.formatted(new Object[]{101, "Tea", 1.255});
        System.out.println(p2);


        BigDecimalPractice.main(args);

    }

}

class BigDecimalPractice {
    public static void main(String[] args) {
        System.out.println("===== Practice 3-2: Use BigDecimal Class and Format Numeric Values ====");
        /*
         * Question 1
         */

        // a)
        double price = 1.85;
        double rate = 0.065;
        price -= price*rate;
        System.out.println(price);
        price = Math.round(price*100)/100.0; // price * 100 = 172.97500000000001, round => 173, / 100.0 = 1.73
        System.out.println(price);
        // b) and c)
        BigDecimal prix, ratio;
        double numCostumers;
        prix = BigDecimal.valueOf(1.85);
        ratio = BigDecimal.valueOf(0.065);
        numCostumers = 100000;
        prix = prix.subtract(prix.multiply(ratio))
                .setScale(2, RoundingMode.HALF_UP);
        System.out.println("prix = " + prix);


        /*
         * Question 2
         */
        // a) et b)
        Locale locale = Locale.FRANCE;
        NumberFormat currencyFormat, percentFormat, compactFormat;
        currencyFormat = NumberFormat.getCurrencyInstance(locale);
        percentFormat = NumberFormat.getPercentInstance(locale);
        compactFormat = NumberFormat.getCompactNumberInstance(locale, NumberFormat.Style.SHORT);
        // d)
        percentFormat.setMaximumFractionDigits(2);
        // e)
        currencyFormat.format(prix);
        percentFormat.format(ratio);
        compactFormat.format(numCostumers);
        System.out.println(currencyFormat.format(prix));
        System.out.println(percentFormat.format(ratio));
        System.out.println(compactFormat.format(numCostumers));
    }
}
