package _2_text_date_time_numericObjects.Theory;

/*
 * Formatting and parsing numeric Values
 */

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public class FormattingParsingNumerics {
  public static void main(String[] args) throws ParseException {
      BigDecimal price = BigDecimal.valueOf(2.99);
      Double tax = 0.2;
      Integer quantity = 12345;
      Locale locale = Locale.of("en","GB");
      NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(locale);
      NumberFormat percentFormat = NumberFormat.getPercentInstance(locale);
      NumberFormat numberFormat = NumberFormat.getNumberInstance(locale);
      String formattedPrice = currencyFormat.format(price);
      String formattedTax = percentFormat.format(tax);
      String formattedNumber = numberFormat.format(quantity);
      System.out.println(formattedPrice + " === " + formattedTax + " === " + formattedNumber);
      /*
       * Paaaaaarsing the shit out of it
       */
      BigDecimal p = BigDecimal.valueOf((Double)currencyFormat.parse("£1.7"));
      // double t = Double.valueOf((Double)percentFormat.parse("23%"));
      Double t = (Double) percentFormat.parse("23%");
      Integer q = numberFormat.parse("12,888").intValue();
      System.out.println("--------------------------------------\n");
      System.out.println(p + " == " + t + " == " + q );

  }
}
