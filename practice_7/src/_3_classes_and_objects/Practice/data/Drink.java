package _3_classes_and_objects.Practice.data;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * @author an2s
 **/
public class Drink extends Product{
    public Drink(int id, String name, BigDecimal price, Rating rating) {
        super(id, name, price, rating);
    }

    @Override
    public BigDecimal getDiscount() {
        LocalTime now = LocalTime.now();
        LocalTime beginTime = LocalTime.of(11,30);
        LocalTime endTime = LocalTime.of(14,30);
        return (!(now.isBefore(beginTime)) && !(now.isAfter(endTime))) ? super.getDiscount() : BigDecimal.ZERO;
    }

    @Override
    public Product applyRating(Rating newRating) {
        return new Drink(getId(), getName(), getPrice(), newRating);
    }
}
