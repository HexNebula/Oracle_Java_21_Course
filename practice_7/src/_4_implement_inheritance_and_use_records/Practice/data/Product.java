package _4_implement_inheritance_and_use_records.Practice.data;

import _3_classes_and_objects.Practice.data.Rating;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*; // [9.1] widened from `java.util.Objects` when collections came in

import static java.math.RoundingMode.HALF_UP;

/**
 * @author an2s
 **/
// [7.1] `implements Rateable<Product>` added — rating behaviour moved out into the interface.
// [13] `Serializable` added so ProductManager.dumpData can write the whole map with
//      ObjectOutputStream. Marker interface — no methods, it just grants permission.
//      Food and Drink inherit it, which is why javac warns about serialVersionUID on all three.
public sealed abstract class Product implements Rateable<Product>, Serializable permits Food, Drink {
    private final int id;
    private final String name;
    private final BigDecimal price;
    private final Rating rating;

    public static final BigDecimal DISCOUNT_RATE = BigDecimal.valueOf(0.1);


    public Product(int id, String name, BigDecimal price, Rating rating) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.rating = rating;
    }





    public int getId() {
        return id;
    }


    public String getName() {
        return name;
    }


    public BigDecimal getPrice() {
        return price;
    }


    public Rating getRating() {
        return rating;
    }

    public BigDecimal getDiscount(){
        return this.price.multiply(DISCOUNT_RATE).setScale(2, HALF_UP);
    }

    public abstract Product applyRating(Rating newRating);


    public LocalDate getBestBefore() {
        return LocalDate.now();
    }

    @Override
    public String toString() {
        return """
                Product { id = %d, name = '%s', price = %f, discount = %f, rating = %s, best before = %s }""".formatted(id, name, price, getDiscount(),rating.getStars(), getBestBefore());
    }

    @Override
    public boolean equals(Object o) {
        // Not-null check isn't necessary since instanceof null return false anyways
        if (!(o instanceof Product)) return false;
        Product product = (Product) o;
        // [9.2] name comparison dropped (was `id == product.id && name.equals(product.name)`).
        //       Needed because applyRating returns a new Product and the map lookup must still
        //       match on id alone — and it keeps equals consistent with hashCode(id).
        return (id == product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
