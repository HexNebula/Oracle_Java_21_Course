package _3_classes_and_objects.Practice.data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author an2s
 **/
public class Food extends Product{
    private LocalDate bestBefore;

    public Food(int id, String name, BigDecimal price, Rating rating, LocalDate bestBefore){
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
