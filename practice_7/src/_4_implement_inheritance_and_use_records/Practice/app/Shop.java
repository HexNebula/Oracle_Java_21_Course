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
        pm.printProductReport(101);
        p1 = pm.reviewProduct(101, FIVE_STARS, "Moroccan Tea with mint");
        p1 = pm.reviewProduct(101, ONE_STAR, "Zayd ne3na3 i watay a tabbant");
        p1 = pm.reviewProduct(101, TWO_STARS, "It wasn't hot enough");
        p1 = pm.reviewProduct(101, THREE_STARS, "They used too much sugar");
        p1 = pm.reviewProduct(101, FOUR_STARS, "Almost perfect");
        pm.printProductReport(101);

        Product p2 = pm.createProduct(102, "Coffee", BigDecimal.valueOf(1.99), NOT_RATED);
        p2 = pm.reviewProduct(102, THREE_STARS, "Coffee was ok");
        p2 = pm.reviewProduct(102, ONE_STAR, "The coffee was burnt");
        p2 = pm.reviewProduct(102, FIVE_STARS, "Samir's coffee is the best on ma city");
        pm.printProductReport(102);

        Product p3 = pm.createProduct(103, "Cake", BigDecimal.valueOf(3.99),
                NOT_RATED, LocalDate.now().plusDays(2));
        p3 = pm.reviewProduct(103, FIVE_STARS, "Very nice cake");
        p3 = pm.reviewProduct(103, FOUR_STARS, "Zidou lina chocolate asahbi");
        p3 = pm.reviewProduct(103, FIVE_STARS, "This cake is perfecto !");
        pm.printProductReport(103);

        Product p4 = pm.createProduct(104, "Cookie", BigDecimal.valueOf(2.99),
                NOT_RATED, LocalDate.now());
        p4 = pm.reviewProduct(104, THREE_STARS, "Just another cookie");
        p4 = pm.reviewProduct(104, THREE_STARS, "Ok");
        pm.printProductReport(104);

        Product p5 = pm.createProduct(105, "Hot Chocolate", BigDecimal.valueOf(2.50),
                NOT_RATED);
        p5 = pm.reviewProduct(105, FOUR_STARS, "Tasty!");
        p5 = pm.reviewProduct(105, ONE_STAR, "Tastes like piss");
        pm.printProductReport(105);

        Product p6 = pm.createProduct(106, "Chocolate", BigDecimal.valueOf(2.5), NOT_RATED,
                LocalDate.now().plusDays(3));
        p6 = pm.reviewProduct(106, TWO_STARS, "Too sweet");
        p6 = pm.reviewProduct(106, THREE_STARS, "Better then cookie");
        p6 = pm.reviewProduct(106, TWO_STARS, "Too bitter");
        p6 = pm.reviewProduct(106, ONE_STAR, "I don't get it!");
        pm.printProductReport(106);
    }
}
