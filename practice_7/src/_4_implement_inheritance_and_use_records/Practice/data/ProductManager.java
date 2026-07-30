package _4_implement_inheritance_and_use_records.Practice.data;

import _4_implement_inheritance_and_use_records.Practice.data.Product;
import _3_classes_and_objects.Practice.data.Rating;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * @author an2s
 * <p>
 * Commit legend (see PROGRESS.md):
 * [7.1]  7bec88c  Rateable interface
 * [7.2]  93c2fbf  localized review/rating reporting
 * [8.1]  6c82d9f  multiple reviews via array
 * [9.1]  82a1a6a  Map<Product, List<Review>> replaces the array
 * [9.2]  c1b90a9  review sorting + findProduct/id-based overloads
 * [9.2b] 6026f29  callers stop reassigning the returned Product
 * [10]   614f2a7  ResourceFormatter + Comparator-driven printProducts
 * [11]   uncommitted  imperative loops rewritten as Stream pipelines; filtering + grouping
 **/
public class ProductManager {

    // [7.2] state was a single Product + single Review held by the manager itself.
    // [8.1] the single Review became `Review[] reviews = new Review[5]`, grown by Arrays.copyOf.
    // [9.1] both dropped: one manager now holds ALL products, each mapped to its own review list,
    //       so nothing is "the current product" anymore.
    // private Product product;
    // private Review[] reviews = new Review[5];
    private Map<Product, List<Review>> products = new HashMap<>();
    // [10] the four raw formatting fields below moved into the ResourceFormatter inner class,
    //      and the manager now just points at one of the pre-built formatters.
    private ResourceFormatter formatter;
    private static Map<String, ResourceFormatter> formatters =
            // keys must match Locale#toLanguageTag output — Locale.UK is "en-GB", not "en-UK"
            Map.of("en-GB", new ResourceFormatter(Locale.UK), "en-US", new ResourceFormatter(Locale.US), "fr-FR", new ResourceFormatter(Locale.FRANCE), "ru-RU", new ResourceFormatter(Locale.of("ru", "RU")), "zh-CH", new ResourceFormatter(Locale.CHINA));

    // [10] new: bundles locale + bundle + date/number formatters into one reusable unit.
    //      Before this, ProductManager owned these fields directly and rebuilt them per instance,
    //      and every format call was inlined into printProductReport.
    private static class ResourceFormatter {
        private Locale locale;
        private ResourceBundle resourceBundle;
        private DateTimeFormatter dateTimeFormatter;
        private NumberFormat numberFormat;

        private ResourceFormatter(Locale locale) {
            this.locale = locale;
            this.resourceBundle = ResourceBundle.getBundle("_4_implement_inheritance_and_use_records.Practice.data.resources", locale);
            this.dateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).localizedBy(locale);
            this.numberFormat = NumberFormat.getCurrencyInstance(locale);
        }


        private String formatProduct(Product product) {
            String type = switch (product) {
                case Food food -> resourceBundle.getString("food");
                case Drink drink -> resourceBundle.getString("drink");
            };

            return MessageFormat.format(resourceBundle.getString("product"), product.getName(), numberFormat.format(product.getPrice()), product.getRating().getStars(), dateTimeFormatter.format(product.getBestBefore()), type);
        }

        private String formatReview(Review review) {
            return MessageFormat.format(resourceBundle.getString("review"), review.rating().getStars(), review.comments());
        }

        private String getText(String key) {
            return resourceBundle.getString(key);
        }
    }


    // [10] new primary constructor: pick a formatter by language tag instead of building one.
    public ProductManager(String languageTag) {
        changeLocale(languageTag);
    }

    // [7.2] originally THE constructor — it built resourceBundle/dateTimeFormatter/numberFormat inline.
    // [10]  demoted to a thin delegate so old Locale-based callers still compile.
    public ProductManager(Locale locale) {
        this(locale.toLanguageTag());
    }


    // [9.1] both overloads: `product` went from a field assignment to a local + putIfAbsent,
    //       registering the product in the map with an empty review list.
    public Product createProduct(int id, String name, BigDecimal price, Rating rating, LocalDate bestBefore) {
        Product product = new Food(id, name, price, rating, bestBefore);
        products.putIfAbsent(product, new ArrayList<>());
        return product;
    }

    public Product createProduct(int id, String name, BigDecimal price, Rating rating) {
        Product product = new Drink(id, name, price, rating);
        products.putIfAbsent(product, new ArrayList<>());
        return product;
    }

    // [9.2] new: linear search over the keySet so callers can work with plain ids
    //       instead of holding onto Product references.
    // [11]  the manual loop + `result`/`break` became filter().findFirst(). Same linear scan,
    //       but short-circuiting is now the stream's job. Old version kept below for contrast.
    public Product findProduct(int productId) {
        /*
        Product result = null;
        for (Product product : products.keySet()) {
            if (product.getId() == productId) {
                result = product;
                break;
            }
        }
        return result;
         */
        return products.keySet().stream()
                .filter(p -> p.getId() == productId)
                .findFirst()
                .orElse(null); // [11] orElse, not orElseGet — the value is a constant, no supplier needed
    }

    // [7.2] first version: `review = new Review(...)` + `product.applyRating(rating)` — one review, rating
    //       taken straight from the new review.
    // [8.1] grew the array when full, scanned for the first null slot to insert, and averaged all
    //       ratings via Rateable.convertToRating(round(sum/i)).
    // [9.1] rewritten for the map: pull the product's review list, remove the key (its hashCode is
    //       rating-independent but the re-rated Product is a NEW object), average, re-put under the new key.
    public Product reviewProduct(Product product, Rating rating, String comments) {

        List<Review> reviews = products.get(product);

        products.remove(product);
        Review review = new Review(rating, comments);
        reviews.add(review);
        Collections.sort(reviews); // [9.2] added — relies on Review implementing Comparable

        // [8.1] leftovers: `i` and `reviewed` drove the array-slot scan loop.
        // [9.1] the loop became a for-each over the list, so both are now dead.
        // [11] manual sum-then-divide replaced by mapToInt().average(), which returns an
        //      OptionalDouble — so the empty-list case is handled by orElse(0) instead of
        //      dividing by reviews.size() and blowing up. Old version kept below for contrast.
        /*
        int sum = 0;
        boolean reviewed = false;

        for (Review r : reviews) {
            sum += r.rating().ordinal();
        }

        product = product.applyRating(Rateable.convertToRating(Math.round((float) sum / reviews.size())));
         */
        product = product.applyRating(Rateable.convertToRating(
                (int) Math.round(
                        reviews.stream()
                                .mapToInt(r -> r.rating().ordinal())
                                .average()
                                .orElse(0)
                )
            )
        );

        products.put(product, reviews);
        return product;
    }

    // [9.2] new: id-based overload, so Shop no longer needs to pass Product references around.
    public Product reviewProduct(int id, Rating rating, String comments) {
        Product product = findProduct(id);
        if (product == null) return null;
        return reviewProduct(product, rating, comments);
    }

    // [init] started as `txt.append(product)` + "Not reviewed" — plain toString, no locale.
    // [7.2]  switched to MessageFormat + ResourceBundle keys (product/review/no.reviews/food/drink).
    // [8.1]  single-review branch became a loop over the array, breaking at the first null.
    // [9.1]  takes the Product as a parameter (no more manager-held "current product"), loops the List.
    // [10]   all the inline MessageFormat calls collapsed into formatter.formatProduct/formatReview.
    //        That refactor also dropped the append on the no.reviews branch — restored below.
    // [11]   the review loop became a stream mapped to formatted lines and joined; the
    //        empty check turned into a proper if/else so the two paths are mutually exclusive.
    public void printProductReport(Product product) {
        StringBuilder txt = new StringBuilder();
        List<Review> reviews = products.get(product);
        txt.append(formatter.formatProduct(product));
        txt.append('\n');
//        for (Review r : reviews) {
//            txt.append(formatter.formatReview(r));
//            txt.append('\n');
//        }
//        if (reviews.isEmpty()) {
//            txt.append(formatter.getText("no.reviews"));
//            txt.append('\n');
//        }
        if (reviews.isEmpty()) {
            txt.append(formatter.getText("no.reviews"));
        } else {
            txt.append(
                    reviews.stream()
                            .map(r -> formatter.formatReview(r) + '\n')
                            .collect(Collectors.joining())
            );
        }
        System.out.println(txt);
    }

    // [9.2] new: id-based overload matching reviewProduct(int, ...).
    public void printProductReport(int id) {
        printProductReport(findProduct(id));
    }

    // [10] new: dumps every product sorted by a caller-supplied Comparator — the first place
    //      the code hands sorting policy to the caller instead of hardcoding it.
    // [11] gained a Predicate<Product> filter param, and the copy-list-then-sort loop became a
    //      stream pipeline collected with Collectors.joining.
    public void printProducts(Predicate<Product> filter, Comparator<Product> sorter) {
        /*
        List<Product> productList = new ArrayList<>(products.keySet());
        productList.sort(sorter);
        StringBuilder txt = new StringBuilder();
        for (Product p : productList) {
            txt.append(formatter.formatProduct(p));
            txt.append('\n');
        }
       */
        StringBuilder txt = new StringBuilder();
        txt.append(
                products.keySet().stream()
                        // filter before sorted: no point ordering elements that get discarded
                        .filter(filter)
                        .sorted(sorter)
                        .map(p -> formatter.formatProduct(p) + '\n')
                        .collect(Collectors.joining())
        );
        /* Another way with using forEach
        products.keySet().stream()
                .sorted(sorter)
                .forEach(p ->
                        txt.append(formatter.formatProduct(p) + '\n'));
         */
        System.out.println(txt);
    }

    // [10] new: locale is now switchable at runtime. Before this it was fixed at construction.
    public void changeLocale(String languageTag) {
        formatter = formatters.getOrDefault(languageTag, formatters.get("en-GB"));
    }


    // [10] new
    public static Set<String> getSupportedLocals() {
        return formatters.keySet();
    }

    // [11] new: the first real grouping collector in the codebase. Buckets products by their
    //      star string, sums each bucket's discount, then collectingAndThen runs the total
    //      through the locale's currency formatter — so the Map values come back display-ready.
    //      Note Drink.getDiscount() is happy-hour gated (11:30–14:30) and returns ZERO outside
    //      that window, so drink buckets legitimately read as 0.00 most of the day.
    public Map<String, String> getDiscounts(){
        return products.keySet()
                .stream()
                .collect(Collectors.groupingBy(
                        product -> product.getRating().getStars(),
                        Collectors.collectingAndThen(
                                Collectors.summingDouble(
                                        product -> product.getDiscount().doubleValue()
                                ),
                                discount -> formatter.numberFormat.format(discount)
                                )
                        )
                );
    }


}
