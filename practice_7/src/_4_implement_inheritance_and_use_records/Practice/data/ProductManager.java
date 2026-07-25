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

/**
 * @author an2s
 **/
public class ProductManager {

    // private Product product;
    // private Review[] reviews = new Review[5];
    private Map<Product, List<Review>> products = new HashMap<>();
    private ResourceFormatter formatter;
    private static Map<String, ResourceFormatter> formatters =
            Map.of("en-UK", new ResourceFormatter(Locale.UK),
                    "en-US", new ResourceFormatter(Locale.US),
                    "fr-FR", new ResourceFormatter(Locale.FRANCE),
                    "ru-RU", new ResourceFormatter(Locale.of("ru", "RU")),
                    "zh-CH", new ResourceFormatter(Locale.CHINA));

    private static class ResourceFormatter {
        private Locale locale;
        private ResourceBundle resourceBundle;
        private DateTimeFormatter dateTimeFormatter;
        private NumberFormat numberFormat;

        private ResourceFormatter(Locale locale) {
            this.locale = locale;
            this.resourceBundle = ResourceBundle.getBundle("_4_implement_inheritance_and_use_records.Practice.data.resources", locale);
            this.dateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
                    .localizedBy(locale);
            this.numberFormat = NumberFormat.getCurrencyInstance(locale);
        }


        private String formatProduct(Product product) {
            String type = switch (product) {
                case Food food -> resourceBundle.getString("food");
                case Drink drink -> resourceBundle.getString("drink");
            };

            return MessageFormat.format(resourceBundle.getString("product"),
                    product.getName(),
                    numberFormat.format(product.getPrice()),
                    product.getRating().getStars(),
                    dateTimeFormatter.format(product.getBestBefore()),
                    type);
        }

        private String formatReview(Review review) {
            return MessageFormat.format(resourceBundle.getString("review"),
                    review.rating().getStars(),
                    review.comments());
        }

        private String getText(String key) {
            return resourceBundle.getString(key);
        }
    }


    public ProductManager(String languageTag) {
        changeLocale(languageTag);
    }

    public ProductManager(Locale locale) {
        this(locale.toLanguageTag());
    }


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

    public Product findProduct(int productId) {
        Product result = null;
        for (Product product : products.keySet()) {
            if (product.getId() == productId) {
                result = product;
                break;
            }
        }
        return result;
    }

    public Product reviewProduct(Product product, Rating rating, String comments) {

        List<Review> reviews = products.get(product);

        products.remove(product);
        Review review = new Review(rating, comments);
        reviews.add(review);
        Collections.sort(reviews);

        int sum = 0, i = 0;
        boolean reviewed = false;

        for (Review r : reviews) {
            sum += r.rating().ordinal();
        }

        product = product.applyRating(Rateable.convertToRating(Math.round((float) sum / reviews.size())));
        products.put(product, reviews);
        return product;
    }

    public Product reviewProduct(int id, Rating rating, String comments) {
        Product product = findProduct(id);
        if (product == null) return null;
        return reviewProduct(product, rating, comments);
    }

    public void printProductReport(Product product) {
        StringBuilder txt = new StringBuilder();
        List<Review> reviews = products.get(product);
        txt.append(formatter.formatProduct(product));
        txt.append('\n');
        for (Review r : reviews) {
            txt.append(formatter.formatReview(r));
            txt.append('\n');
        }
        if (reviews.isEmpty()) {
            formatter.getText("no.reviews");
        }
        System.out.println(txt);
    }

    public void printProductReport(int id) {
        printProductReport(findProduct(id));
    }

    public void printProducts(Comparator<Product> sorter){
        List<Product> productList = new ArrayList<>(products.keySet());
        productList.sort(sorter);
        StringBuilder txt = new StringBuilder();
        for(Product p : productList){
            txt.append(formatter.formatProduct(p));
            txt.append('\n');
        }
        System.out.println(txt);
    }

    public void changeLocale(String languageTag) {
        formatter = formatters.getOrDefault(languageTag, formatters.get("en-UK"));
    }


    public static Set<String> getSupportedLocals() {
        return formatters.keySet();
    }


}
