package _2_text_date_time_numericObjects.Theory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;

public class LocalDateTimePractice {
    public static void main(String[] args){
        LocalDate today = LocalDate.now();
        System.out.println(today);
        LocalTime thisInstant = LocalTime.now();
        System.out.println(thisInstant);
        LocalDateTime fullTime = LocalDateTime.now();
        System.out.println(fullTime);
        LocalDate birthday = LocalDate.of(2001, Month.SEPTEMBER,22);
        System.out.println("My birthday is : " + birthday);
        LocalDateTime dt = LocalDate.of(2001,9,11).atTime(10,15);
        System.out.println(dt);
    }
}
