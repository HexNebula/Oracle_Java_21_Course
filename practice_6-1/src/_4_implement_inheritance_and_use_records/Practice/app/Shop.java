package _4_implement_inheritance_and_use_records.Practice.app;

import _3_classes_and_objects.Practice.data.Rating;
import _4_implement_inheritance_and_use_records.Practice.data.Drink;
import _4_implement_inheritance_and_use_records.Practice.data.Food;
import _4_implement_inheritance_and_use_records.Practice.data.Product;
import _4_implement_inheritance_and_use_records.Practice.data.ProductManager;

import java.math.BigDecimal;
import java.time.LocalDate;


public class Shop {
    public static void main(String[] args) {
        ProductManager pm = new ProductManager();
//        Product p1 = new Product();
//        p1.setId(101);
//        p1.setName("Tea");
//        p1.setPrice(BigDecimal.valueOf(1.99));

        Product p1 = pm.createProduct(101, "Tea", BigDecimal.valueOf(1.99), Rating.NOT_RATED);
        p1 = pm.reviewProduct(p1, Rating.FIVE_STARS, "Ahssan product fik ya had shop");
//        Product p2 = pm.createProduct(102, "Coffee", BigDecimal.valueOf(2.99), Rating.FOUR_STARS);
//        Product p3 = pm.createProduct(103, "Cake", BigDecimal.valueOf(3.99), Rating.FIVE_STARS, LocalDate.now().plusDays(2));
//        Product p4 = pm.createProduct(105, "Cookie", BigDecimal.valueOf(1.5), Rating.ONE_STAR, LocalDate.now().minusDays(3));
        //ImmutableProduct p5 = new ImmutableProduct(Rating.THREE_STARS);
//        Product p5 = p3.applyRating(Rating.TWO_STARS);
//        System.out.println(p1.getId() + " " + p1.getName() + " " + p1.getPrice() + " " + p1.getRating().getStars() );
//        System.out.println(p2.getId() + " " + p2.getName() + " " + p2.getPrice() + " " + p2.getRating().getStars() );
//        System.out.println(p3.getId() + " " + p3.getName() + " " + p3.getPrice() + " " + p3.getRating().getStars() );
//        System.out.println(p4.getId() + " " + p4.getName() + " " + p4.getPrice() + " " + p4.getRating().getStars() );
//        System.out.println("-------------------------------------------------");
//        System.out.println(p1);
//        System.out.println(p2);
//        System.out.println(p3);
//        System.out.println(p4);
//        System.out.println(p5);
//        Product p6 = pm.createProduct(104, "Chocolate", BigDecimal.valueOf(2.99), Rating.FIVE_STARS);
//        Product p7 = pm.createProduct(104, "Chocolate", BigDecimal.valueOf(2.99), Rating.FIVE_STARS, LocalDate.now().plusDays(2));
//        Product p8 = p4.applyRating(Rating.FIVE_STARS);
//        Product p9 = p1.applyRating(Rating.ONE_STAR);
//        System.out.println("""
//                Equals part => ---------------------------------------""");
//        System.out.println(p6.equals(p7));
//        System.out.println(p8 + "\n" + p9);
//
//        System.out.println(p3.getBestBefore());
//        System.out.println(p1.getBestBefore());
        pm.printProductReport();
    }
}
