package _4_implement_inheritance_and_use_records.Practice.data;

import _4_implement_inheritance_and_use_records.Practice.data.Product;
import _3_classes_and_objects.Practice.data.Rating;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * @author an2s
 **/
public class ProductManager {

    private Product product;
    private Review review;

    public Product createProduct(int id, String name, BigDecimal price, Rating rating, LocalDate bestBefore){
        product = new Food(id, name, price, rating, bestBefore);
        return product;
    }

    public Product createProduct(int id, String name, BigDecimal price, Rating rating){
        product = new Drink(id, name, price, rating);
        return product;
    }

    public Product reviewProduct(Product product, Rating rating, String comments){
        review = new Review(rating, comments);
        this.product = product.applyRating(rating);
        return this.product;
    }

    public void printProductReport(){
        StringBuilder txt = new StringBuilder();
        txt.append(product);
        txt.append('\n');
        if(review != null){
            txt.append(review);
        } else {
            txt.append("Not reviewed");
        }
        txt.append('\n');
        System.out.println(txt);
    }
}
