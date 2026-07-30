package _9_collections.Theory;

/**
 * @author an2s
 **/
// [9.1] created empty. [9.2] made a Product subclass so Main can hold mixed types in one collection.
public class Food extends Product{
    private String name; // shadows Product.name — unused, the super constructor sets the real one
    public Food(String name){
        super(name);
    }
}
