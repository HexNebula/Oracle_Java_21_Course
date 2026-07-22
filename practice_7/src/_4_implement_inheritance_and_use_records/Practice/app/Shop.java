package _4_implement_inheritance_and_use_records.Practice.app;

import _3_classes_and_objects.Practice.data.Rating;
import _4_implement_inheritance_and_use_records.Practice.data.Drink;
import _4_implement_inheritance_and_use_records.Practice.data.Food;
import _4_implement_inheritance_and_use_records.Practice.data.Product;
import _4_implement_inheritance_and_use_records.Practice.data.ProductManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

import static _3_classes_and_objects.Practice.data.Rating.*;


public class Shop {
    public static void main(String[] args) {
        ProductManager pm = new ProductManager(Locale.JAPAN);

        Product p1 = pm.createProduct(101, "Tea", BigDecimal.valueOf(1.99), NOT_RATED);
        pm.printProductReport(p1);
        p1 = pm.reviewProduct(p1, FIVE_STARS, "Moroccan Tea with mint");
        p1 = pm.reviewProduct(p1, ONE_STAR, "Zayd ne3na3 i watay a tabbant");
        p1 = pm.reviewProduct(p1, TWO_STARS, "It wasn't hot enough");
        p1 = pm.reviewProduct(p1, THREE_STARS, "They used too much sugar");
        p1 = pm.reviewProduct(p1, FOUR_STARS, "Almost perfect");
        pm.printProductReport(p1);

        Product p2 = pm.createProduct(102, "Coffee", BigDecimal.valueOf(1.99), NOT_RATED);
        p2 = pm.reviewProduct(p2, THREE_STARS, "Coffee was ok");
        p2 = pm.reviewProduct(p2, ONE_STAR, "The coffee was burnt");
        p2 = pm.reviewProduct(p2, FIVE_STARS, "Samir's coffee is the best on ma city");
        pm.printProductReport(p2);

        Product p3 = pm.createProduct(103, "Cake", BigDecimal.valueOf(3.99),
                NOT_RATED, LocalDate.now().plusDays(2));
        p3 = pm.reviewProduct(p3, FIVE_STARS, "Very nice cake");
        p3 = pm.reviewProduct(p3, FOUR_STARS, "Zidou lina chocolate asahbi");
        p3 = pm.reviewProduct(p3, FIVE_STARS, "This cake is perfecto !");
        pm.printProductReport(p3);

        Product p4 = pm.createProduct(104, "Cookie", BigDecimal.valueOf(2.99),
                NOT_RATED, LocalDate.now());
        p4 = pm.reviewProduct(p4, THREE_STARS, "Just another cookie");
        p4 = pm.reviewProduct(p4, THREE_STARS, "Ok");
        pm.printProductReport(p4);

        Product p5 = pm.createProduct(105, "Hot Chocolate", BigDecimal.valueOf(2.50),
                NOT_RATED);
        p5 = pm.reviewProduct(p5, FOUR_STARS, "Tasty!");
        p5 = pm.reviewProduct(p5, ONE_STAR, "Tastes like piss");
        pm.printProductReport(p5);

        Product p6 = pm.createProduct(106, "Chocolate", BigDecimal.valueOf(2.5), NOT_RATED,
                LocalDate.now().plusDays(3));
        p6 = pm.reviewProduct(p6, TWO_STARS, "Too sweet");
        p6 = pm.reviewProduct(p6, THREE_STARS, "Better then cookie");
        p6 = pm.reviewProduct(p6, TWO_STARS, "Too bitter");
        p6 = pm.reviewProduct(p6, ONE_STAR, "I don't get it!");
        pm.printProductReport(p6);
    }
}
