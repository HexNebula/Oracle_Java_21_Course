package _4_implement_inheritance_and_use_records.Practice.data;

import _4_implement_inheritance_and_use_records.Practice.data.Product;
import _3_classes_and_objects.Practice.data.Rating;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * @author an2s
 **/
public final class Drink extends Product {
    Drink(int id, String name, BigDecimal price, Rating rating) {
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
