package _4_implement_inheritance_and_use_records.Practice.data;

import _3_classes_and_objects.Practice.data.Rating;

import java.io.Serializable;

/**
 * @author an2s
 **/
// [9.2] `implements Comparable<Review>` added so Collections.sort(reviews) in
//       ProductManager.reviewProduct can order reviews by rating.
// [13] `Serializable` added alongside Product — the map values have to be serializable too, or
//      dumpData fails at runtime on the List<Review> half of the graph.
public record Review(Rating rating, String comments) implements Comparable<Review>, Serializable {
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
