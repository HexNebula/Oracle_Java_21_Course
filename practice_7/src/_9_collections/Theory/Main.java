package _9_collections.Theory;

import _3_classes_and_objects.Practice.data.Rating;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * @author an2s
 *
 * [9.1] 82a1a6a — created as an empty stub alongside Product/Food/Drink.
 * [9.2] c1b90a9 — filled in: List/Set/Deque construction forms, the LinkedList index gap,
 *                 and the read-only Set.of behaviour. Sandbox for the Collections API that
 *                 the ProductManager rewrite ([9.1]) started depending on.
 **/
public class Main {
    public static void main(String[] args) {
        // List => ArrayList & LinkedList
        // Create List object
        Product p1 = new Food("Cake");
        Product p2 = new Drink("Tea");
        Set<Product> set1 = new HashSet<>();
        set1.add(p1);
        set1.add(p2);

        List<Product> list1 = new ArrayList<>();
        List<Product> list2 = new ArrayList<>(20);
        List<Product> list3 = new ArrayList<>(set1);
        List<Product> list4 = Arrays.asList(p1,p2);
        List<Product> list5 = List.of(p1,p2);
        // LinkedList
        LinkedList<String> pets = new LinkedList<>();
        pets.add("Cat");
        pets.add("Dog");
        pets.add("Bird");
        pets.set(2, "Chipmunk");
        // pets.add(4, "Monkey"); // won't work since we jumped position 3.
        System.out.println(pets); // [Cat, Dog, Chipmunk]

        Set<Product> productSet1 = new HashSet<>();
        Set<Product> productSet2 = new HashSet<>(20);
        Set<Product> productSet3 = new HashSet<>(20, (float) 0.85);
        Set<Product> productSet4 = new HashSet<>(list4);
        Set<Product> productSet5 = Set.of(p1,p2);
        //productSet5.add(new Product("Coca Cola")); // won't work since Set.of(...) creates a read-only set
        for(var p : productSet5){
            System.out.println(p.getName());
        }
        System.out.println(productSet4);
        System.out.println("======================================================================");
        Deque<Product> menu = new ArrayDeque<>();
    }
}
