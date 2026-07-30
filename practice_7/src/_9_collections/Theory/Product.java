package _9_collections.Theory;

/**
 * @author an2s
 *
 * [9.1] created empty. [9.2] given a name field + constructor/getters so it can be
 * dropped into the collections in Main. Deliberately unrelated to the Practice Product
 * — this one is a throwaway for the Collections theory exercises.
 **/
public class Product {
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Product(String name) {
        this.name = name;
    }
}
