package _3_classes_and_objects.Practice.app;

import _3_classes_and_objects.Practice.data.Product;
import _3_classes_and_objects.Practice.data.Rating;
import _3_classes_and_objects.Practice.data.Drink;
import _3_classes_and_objects.Practice.data.Food;

import java.math.BigDecimal;
import java.time.LocalDate;


public class Shop {
    public static void main(String[] args) {
//        Product p1 = new Product();
//        p1.setId(101);
//        p1.setName("Tea");
//        p1.setPrice(BigDecimal.valueOf(1.99));

        Product p1 = new Drink(101, "Tea", BigDecimal.valueOf(1.99), Rating.THREE_STARS);
        Product p2 = new Drink(102, "Coffee", BigDecimal.valueOf(2.99), Rating.FOUR_STARS);
        Product p3 = new Food(103, "Cake", BigDecimal.valueOf(3.99), Rating.FIVE_STARS, LocalDate.now().plusDays(2));
        Product p4 = new Food(105, "Cookie", BigDecimal.valueOf(1.5), Rating.ONE_STAR, LocalDate.now().minusDays(3));
        //ImmutableProduct p5 = new ImmutableProduct(Rating.THREE_STARS);
        Product p5 = p3.applyRating(Rating.TWO_STARS);
//        System.out.println(p1.getId() + " " + p1.getName() + " " + p1.getPrice() + " " + p1.getRating().getStars() );
//        System.out.println(p2.getId() + " " + p2.getName() + " " + p2.getPrice() + " " + p2.getRating().getStars() );
//        System.out.println(p3.getId() + " " + p3.getName() + " " + p3.getPrice() + " " + p3.getRating().getStars() );
//        System.out.println(p4.getId() + " " + p4.getName() + " " + p4.getPrice() + " " + p4.getRating().getStars() );
        System.out.println("-------------------------------------------------");
        System.out.println(p1);
        System.out.println(p2);
        System.out.println(p3);
        System.out.println(p4);
        System.out.println(p5);
        Product p6 = new Drink(104, "Chocolate", BigDecimal.valueOf(2.99), Rating.FIVE_STARS);
        Product p7 = new Food(104, "Chocolate", BigDecimal.valueOf(2.99), Rating.FIVE_STARS, LocalDate.now().plusDays(2));
        Product p8 = p4.applyRating(Rating.FIVE_STARS);
        Product p9 = p1.applyRating(Rating.ONE_STAR);
        System.out.println("""
                Equals part => ---------------------------------------""");
        System.out.println(p6.equals(p7));
        System.out.println(p8 + "\n" + p9);

        System.out.println(p3.getBestBefore());
        System.out.println(p1.getBestBefore());
    }
}
