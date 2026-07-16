package _2_text_date_time_numericObjects.Theory;

public class WrapperClasses {
    public static void main(String[] args){
        int a = 31;
        Integer a_prime = Integer.valueOf(a);
        int a_prime_prime = a_prime.intValue();
        System.out.printf("value of a = %d, value of a_prime = %d, value of a_prime_prime = %d\n\n", a, a_prime, a_prime_prime);

        String s = "13";
        int num = Integer.parseInt(s); // it'll be 13
        Integer number = Integer.valueOf(s); // same same, but for wrapper
        System.out.println(num);
    }
}
