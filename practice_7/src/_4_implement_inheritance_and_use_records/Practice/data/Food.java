package _4_implement_inheritance_and_use_records.Practice.data;

import _4_implement_inheritance_and_use_records.Practice.data.Product;
import _3_classes_and_objects.Practice.data.Rating;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author an2s
 **/
public final class Food extends Product {
    private LocalDate bestBefore;

    Food(int id, String name, BigDecimal price, Rating rating, LocalDate bestBefore){
        super(id, name, price, rating);
        this.bestBefore = bestBefore;
    }

    @Override
    public LocalDate getBestBefore() {
        return bestBefore;
    }

    @Override
    public String toString() {
        return super.toString() + ", "+bestBefore;
    }

    @Override
    public BigDecimal getDiscount() {
        if (bestBefore.isEqual(LocalDate.now())){
            return super.getDiscount();
        }
        return BigDecimal.ZERO;
    }

    @Override
    public Product applyRating(Rating newRating) {
        return new Food(getId(), getName(), getPrice(), newRating, this.bestBefore);
    }
}
