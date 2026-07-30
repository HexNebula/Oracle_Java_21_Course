package _4_implement_inheritance_and_use_records.Practice.data;

import _3_classes_and_objects.Practice.data.Rating;

/**
 * @author an2s
 **/
// [9.2] `implements Comparable<Review>` added so Collections.sort(reviews) in
//       ProductManager.reviewProduct can order reviews by rating.
public record Review(Rating rating, String comments) implements Comparable<Review> {
    @Override
    public String toString() {
        return """
                Review { rating = %s , Commentaire => "%s "}""".formatted(rating, comments);
    }

    @Override
    public int compareTo(Review o) {
        return this.rating.compareTo(o.rating);
    }
}
