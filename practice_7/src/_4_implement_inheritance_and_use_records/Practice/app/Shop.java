package _4_implement_inheritance_and_use_records.Practice.app;

import _3_classes_and_objects.Practice.data.Rating;
import _4_implement_inheritance_and_use_records.Practice.data.Drink;
import _4_implement_inheritance_and_use_records.Practice.data.Food;
import _4_implement_inheritance_and_use_records.Practice.data.Product;
import _4_implement_inheritance_and_use_records.Practice.data.ProductManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

import static _3_classes_and_objects.Practice.data.Rating.*;


public class Shop {
    public static void main(String[] args) {
        ProductManager pm = new ProductManager("en-GB");

        Product p1 = pm.createProduct(101, "Tea", BigDecimal.valueOf(1.99), NOT_RATED);
        // pm.printProductReport(101);
        pm.reviewProduct(101, FIVE_STARS, "Moroccan Tea with mint");
        pm.reviewProduct(101, ONE_STAR, "Zayd ne3na3 i watay a tabbant");
        pm.reviewProduct(101, TWO_STARS, "It wasn't hot enough");
        pm.reviewProduct(101, THREE_STARS, "They used too much sugar");
        pm.reviewProduct(101, FOUR_STARS, "Almost perfect");
        // pm.printProductReport(101);

        Product p2 = pm.createProduct(102, "Coffee", BigDecimal.valueOf(1.99), NOT_RATED);
        pm.reviewProduct(102, THREE_STARS, "Coffee was ok");
        pm.reviewProduct(102, ONE_STAR, "The coffee was burnt");
        pm.reviewProduct(102, FIVE_STARS, "Samir's coffee is the best on ma city");
        // pm.printProductReport(102);

        Product p3 = pm.createProduct(103, "Cake", BigDecimal.valueOf(3.99),
                NOT_RATED, LocalDate.now().plusDays(2));
        pm.reviewProduct(103, FIVE_STARS, "Very nice cake");
        pm.reviewProduct(103, FOUR_STARS, "Zidou lina chocolate asahbi");
        pm.reviewProduct(103, FIVE_STARS, "This cake is perfecto !");
        // pm.printProductReport(103);

        Product p4 = pm.createProduct(104, "Cookie", BigDecimal.valueOf(2.99),
                NOT_RATED, LocalDate.now());
        pm.reviewProduct(104, THREE_STARS, "Just another cookie");
        pm.reviewProduct(104, THREE_STARS, "Ok");
        //pm.printProductReport(104);

        Product p5 = pm.createProduct(105, "Hot Chocolate", BigDecimal.valueOf(2.50),
                NOT_RATED);
        pm.reviewProduct(105, FOUR_STARS, "Tasty!");
        pm.reviewProduct(105, ONE_STAR, "Tastes like piss");
        // pm.changeLocale("en-GB");
        // pm.printProductReport(105);

        Product p6 = pm.createProduct(106, "Chocolate", BigDecimal.valueOf(2.99), NOT_RATED,
                LocalDate.now().plusDays(3));
        pm.reviewProduct(106, TWO_STARS, "Too sweet");
        pm.reviewProduct(106, THREE_STARS, "Better then cookie");
        pm.reviewProduct(106, TWO_STARS, "Too bitter");
        pm.reviewProduct(106, ONE_STAR, "I don't get it!");
        // pm.printProductReport(106);
        pm.printProducts((product1, product2) -> product2.getRating().ordinal() - product1.getRating().ordinal());
        pm.printProducts((product1, product2) -> product2.getPrice().compareTo(product1.getPrice()));

        Comparator<Product> ratingSorter = (a,b) -> { return b.getRating().ordinal() - a.getRating().ordinal();};
        Comparator<Product> priceSorter = (a,b) -> b.getPrice().compareTo(a.getPrice());
        Comparator<Product> nameSorter = (a,b) -> a.getName().compareTo(b.getName());
        pm.printProducts(ratingSorter.thenComparing(priceSorter).thenComparing(nameSorter));
    }
}
