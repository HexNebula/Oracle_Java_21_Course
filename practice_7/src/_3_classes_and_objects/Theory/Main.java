package _3_classes_and_objects.Theory;

public class Main {
    private int value;
    private String name;

    public int getValue() {
        return value;
    }
    public String getName(){
        return name;
    }

    public static void main(String[] args) {
        Main m = new Main();
        System.out.println(m.getName()); // null since default value of objects is null
        System.out.println(m.getValue()); // 0 since default value of primitive int is 0
    }
}
