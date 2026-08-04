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
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static _3_classes_and_objects.Practice.data.Rating.*;


/**
 * Driver / scratchpad for the ProductManager work. See PROGRESS.md for the full commit walk-through.
 * <p>
 * Commit legend:
 * [7.2]  93c2fbf  most of the commented-out experiments deleted; ProductManager(Locale.JAPAN)
 * [8.1]  6c82d9f  five reviews on one product, to exercise the review array
 * [9.1]  82a1a6a  six products p1..p6, each reported separately
 * [9.2]  c1b90a9  calls switched from Product refs to ids: reviewProduct(101, ...)
 * [9.2b] 6026f29  dropped `p1 = pm.reviewProduct(...)` — the return value was never needed
 * [10]   614f2a7  locale by tag, per-product reports commented out in favour of printProducts
 * [11]   e49551c  getDiscounts() report; printProducts now takes a filter
 * [12]   uncommitted  p1..p6 locals deleted; typed calls replaced by parseReview/parseProduct
 */
public class Shop {
    public static void main(String[] args) {
        // [7.2] was `new ProductManager()`, then `new ProductManager(Locale.JAPAN)`.
        // [10]  language tag instead of Locale — picks a pre-built ResourceFormatter.
        ProductManager pm = new ProductManager("en-GB");

        // [9.1] p1..p6 all created here; before this only p1 (and briefly p2) existed.
        // [9.2]/[9.2b] made the calls id-based and stopped reassigning the locals, leaving them
        // write-only; [12] finally deleted them — the ids in the calls say everything they did.
        pm.createProduct(101, "Tea", BigDecimal.valueOf(1.99), NOT_RATED);
        pm.printProductReport(101); // [12] re-enabled to hit the no-reviews branch before any review lands
        // [10] per-product reports commented out — printProducts at the bottom replaces them.
        // [12] id 42 doesn't exist — uncomment either line to watch findProduct throw and the
        //      manager log it at INFO instead of NPE-ing like it would have before [12].
//        pm.printProductReport(42);
//        pm.reviewProduct(101, FIVE_STARS, "Moroccan Tea with mint");
//        pm.reviewProduct(101, ONE_STAR, "Zayd ne3na3 i watay a tabbant");
//        pm.reviewProduct(101, TWO_STARS, "It wasn't hot enough");
//        pm.reviewProduct(101, THREE_STARS, "They used too much sugar");
//        pm.reviewProduct(42, FOUR_STARS, "Almost perfect");
        // [12] the five typed reviewProduct calls above become text lines parsed by the manager.
        //      Same six reviews, but now the id and star count arrive as untrusted strings.
        pm.parseReview("101, 5, Moroccan Tea with mint");
        pm.parseReview("101, 1, Zayd ne3na3 i watay a tabbant");
        pm.parseReview("101, 2, It wasn't hot enough");
        pm.parseReview("101, 3, They used too much sugar");
        pm.parseReview("101, 3, Almost perfect");
        pm.parseReview("101, 4, Nice cup of coffee");
        pm.printProductReport(101);

        pm.createProduct(102, "Coffee", BigDecimal.valueOf(1.99), NOT_RATED);
        pm.reviewProduct(102, THREE_STARS, "Coffee was ok");
        pm.reviewProduct(102, ONE_STAR, "The coffee was burnt");
        pm.reviewProduct(102, FIVE_STARS, "Samir's coffee is the best on ma city");
        // pm.printProductReport(102);

//        pm.createProduct(103, "Cake", BigDecimal.valueOf(3.99),
//                NOT_RATED, LocalDate.now().plusDays(2));
        // [12] createProduct replaced by a parsed "F" line: type, id, name, price, stars, date.
        //      A "D" line would need one fewer field than product.data.format declares — see PROGRESS.md.
        pm.parseProduct("F, 103, Cake, 3.99, 5, 2022-09-22");
        pm.reviewProduct(103, FIVE_STARS, "Very nice cake");
        pm.reviewProduct(103, FOUR_STARS, "Zidou lina chocolate asahbi");
        pm.reviewProduct(103, FIVE_STARS, "This cake is perfecto !");
        pm.printProductReport(103);

        pm.createProduct(104, "Cookie", BigDecimal.valueOf(2.99),
                NOT_RATED, LocalDate.now());
        pm.reviewProduct(104, THREE_STARS, "Just another cookie");
        pm.reviewProduct(104, THREE_STARS, "Ok");
        //pm.printProductReport(104);

        pm.createProduct(105, "Hot Chocolate", BigDecimal.valueOf(2.50),
                NOT_RATED);
        pm.reviewProduct(105, FOUR_STARS, "Tasty!");
        pm.reviewProduct(105, ONE_STAR, "Tastes like piss");
        // pm.changeLocale("en-GB");
        // pm.printProductReport(105);

        pm.createProduct(106, "Chocolate", BigDecimal.valueOf(2.99), NOT_RATED,
                LocalDate.now().plusDays(3));
        // [11] two of the four reviews commented out, so 106 averages to TWO_STARS
        //      instead of TWO_STARS-ish — keeps the grouping in getDiscounts() interesting.
        //pm.reviewProduct(106, TWO_STARS, "Too sweet");
        //pm.reviewProduct(106, THREE_STARS, "Better then cookie");
        pm.reviewProduct(106, TWO_STARS, "Too bitter");
        pm.reviewProduct(106, ONE_STAR, "I don't get it!");
        pm.printProductReport(106); // [11] re-enabled, to exercise the stream-based review printing

        // [11] new: discounts totalled per rating bucket, already currency-formatted by the manager.
        //      Drinks show 0.00 outside happy hour (11:30–14:30) — that's Drink.getDiscount, not a bug.
        pm.getDiscounts().forEach(
                (rating, discount) -> System.out.println(rating + '\t' + discount)
        );

        // [10] everything below is new: inline Comparator lambdas, then named comparators
        //      chained with thenComparing (rating desc -> price desc -> name asc).
        // [11] printProducts gained a Predicate — here: only products under £2.
        pm.printProducts(p -> p.getPrice().floatValue() < 2, (product1, product2) -> product2.getRating().ordinal() - product1.getRating().ordinal());
        //pm.printProducts((product1, product2) -> product2.getPrice().compareTo(product1.getPrice()));

        Comparator<Product> ratingSorter = (a, b) -> {
            return b.getRating().ordinal() - a.getRating().ordinal();
        };
        Comparator<Product> priceSorter = (a, b) -> b.getPrice().compareTo(a.getPrice());
        Comparator<Product> nameSorter = (a, b) -> a.getName().compareTo(b.getName());
        //pm.printProducts(ratingSorter.thenComparing(priceSorter).thenComparing(nameSorter));
    }
}
