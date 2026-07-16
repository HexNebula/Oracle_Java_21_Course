package _4_implement_inheritance_and_use_records.Theory;

import _3_classes_and_objects.Practice.data.Product;

import java.time.LocalDate;

/**
 * @author an2s
 **/
public class Main {
    public static void main(String[] args) {
        LocalDate now = LocalDate.now();
        System.out.println(now);
        System.out.println(now.plusDays(1));
    }
}
