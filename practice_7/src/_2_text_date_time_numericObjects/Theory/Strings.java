package _2_text_date_time_numericObjects.Theory;

public class Strings {
    public static void main(String[] args){
        String firstName = "Anas";
        String lastName = " Madani";
        System.out.println(firstName.concat(lastName));

        System.out.println(1+1+"u"); // 2u
        System.out.println("u"+1+1); // u11
        System.out.println("u"+(1+1)); // u2

        char a = 'a';
        char b = 'b';
        char c = 'c';
        System.out.println((int)a);

        StringBuilder str = new StringBuilder("Anas");
        str.append(" MADANI");
        System.out.println("str = " + str);

        String textBlock = """
                Hey my name is "Anas MADANI", I'm a software engineer,
                but i still unemployed at the moment.
                
                Cordialement, Cheers.
                """;
        System.out.println(textBlock);
    }
}
