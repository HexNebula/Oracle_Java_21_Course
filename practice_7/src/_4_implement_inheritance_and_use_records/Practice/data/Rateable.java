package _4_implement_inheritance_and_use_records.Practice.data;

import _3_classes_and_objects.Practice.data.Rating;

/**
 * @author an2s
 **/

@FunctionalInterface
public interface Rateable<T> {
    static final Rating DEFAULT_RATING = Rating.NOT_RATED; // no need for public final ..., cuz default access modifier
                                                           // in interfaces is pulic
    T applyRating(Rating rating);
    default Rating getRating(){
        return DEFAULT_RATING;
    }
    default T applyRating(int stars){
        return applyRating(convertToRating(stars));
    }
    static Rating convertToRating(int stars){
        return switch (stars) {
            case 1 -> Rating.ONE_STAR;
            case 2 -> Rating.TWO_STARS;
            case 3 -> Rating.THREE_STARS;
            case 4 -> Rating.FOUR_STARS;
            case 5 -> Rating.FIVE_STARS;
            default -> DEFAULT_RATING;
        };
    }
}
