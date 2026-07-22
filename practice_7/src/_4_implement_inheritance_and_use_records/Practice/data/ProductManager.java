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
    private Locale locale;
    private ResourceBundle resourceBundle;
    private DateTimeFormatter dateTimeFormatter;
    private NumberFormat numberFormat;


    public ProductManager(Locale locale) {
        this.locale = locale;
        resourceBundle = ResourceBundle.getBundle("_4_implement_inheritance_and_use_records.Practice.data.resources", locale);
        dateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
                .localizedBy(locale);
        numberFormat = NumberFormat.getCurrencyInstance(locale);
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

    public Product findProduct(int productId){
        Product result = null;
        for(Product product : products.keySet()){
            if (product.getId() == productId){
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
        String type = switch (product) {
            case Food food -> resourceBundle.getString("food");
            case Drink drink -> resourceBundle.getString("drink");
        };
        txt.append(MessageFormat.format(resourceBundle.getString("product"),
                product.getName(),
                numberFormat.format(product.getPrice()),
                product.getRating().getStars(),
                dateTimeFormatter.format(product.getBestBefore()),
                type));
        txt.append('\n');
        for (Review r : reviews) {
            txt.append(MessageFormat.format(resourceBundle.getString("review"),
                    r.rating().getStars(),
                    r.comments()));
            txt.append('\n');
        }
        if (reviews.isEmpty()) {
            txt.append(resourceBundle.getString("no.reviews"));
            txt.append('\n');
        }
        System.out.println(txt);
    }

    public void printProductReport(int id) {
        printProductReport(findProduct(id));
    }


}
