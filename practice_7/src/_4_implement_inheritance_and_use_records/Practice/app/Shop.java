package _4_implement_inheritance_and_use_records.Practice.app;

import _3_classes_and_objects.Practice.data.Rating;
import _4_implement_inheritance_and_use_records.Practice.data.Drink;
import _4_implement_inheritance_and_use_records.Practice.data.Food;
import _4_implement_inheritance_and_use_records.Practice.data.Product;
import _4_implement_inheritance_and_use_records.Practice.data.ProductManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;


public class Shop {
    public static void main(String[] args) {
        ProductManager pm = new ProductManager(Locale.JAPAN);
        Product p1 = pm.createProduct(101, "Tea", BigDecimal.valueOf(1.99), Rating.NOT_RATED);
        pm.printProductReport();
        p1 = pm.reviewProduct(p1, Rating.FIVE_STARS, "Moroccan Tea with mint");
        pm.printProductReport();
        Product p2 = pm.createProduct(102, "Couscous", BigDecimal.valueOf(30.99), Rating.FIVE_STARS, LocalDate.now());
        pm.printProductReport();
    }
}
