package _3_classes_and_objects.Practice.data;

import java.math.BigDecimal;
import static java.math.RoundingMode.HALF_UP;

/**
 * @author an2s
 **/
public class ImmutableProduct {
    private final int id;
    private final String name;
    private final BigDecimal price;
    private Rating rating;

    public static final BigDecimal DISCOUNT_RATE = BigDecimal.valueOf(0.1);


    public ImmutableProduct(int id, String name, BigDecimal price, Rating rating) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.rating = rating;
    }

    public ImmutableProduct(int id, String name, BigDecimal price) {
        this(id, name, price, Rating.NOT_RATED);
    }

    public ImmutableProduct(){
        this(-1,null,null);
    }

    public int getId() {
        return id;
    }

//    public void setId(final int id) {
//        this.id = id;
//    }

    public String getName() {
        return name;
    }

//    public void setName(final String name) {
//        this.name = name;
//    }

    public BigDecimal getPrice() {
        return price;
    }

//    public void setPrice(final BigDecimal price) {
//        // price = BigDecimal.ONE; cannot do this cuz price is final
//        this.price = price;
//    }

    public Rating getRating() {
        return rating;
    }

    public BigDecimal getDiscount(){
        return this.price.multiply(DISCOUNT_RATE).setScale(2, HALF_UP);
    }

    public ImmutableProduct applyRating(Rating newRating){
        return new ImmutableProduct(id, name, price, newRating);
    }
}
