package by.it.group451051.malezh.lesson03;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

// Lesson 3. B_Huffman.
// Восстановите строку по её коду и беспрефиксному коду символов.

public class B_Huffman {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream inputStream = B_Huffman.class.getResourceAsStream("dataB.txt");
        B_Huffman instance = new B_Huffman();
        String result = instance.decode(inputStream);
        System.out.println(result);
    }

    String decode(InputStream inputStream) throws FileNotFoundException {
        StringBuilder result = new StringBuilder();
        Scanner scanner = new Scanner(inputStream);
        int count = scanner.nextInt();
        int length = scanner.nextInt();

        Map<String, Character> codeToChar = new HashMap<>(count * 2);
        for (int i = 0; i < count; i++) {
            String letterToken = scanner.next(); // формат "a:"
            String code = scanner.next();
            codeToChar.put(code, letterToken.charAt(0));
        }

        String encoded = length > 0 ? scanner.next() : "";
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < encoded.length(); i++) {
            current.append(encoded.charAt(i));
            Character ch = codeToChar.get(current.toString());
            if (ch != null) {
                result.append(ch);
                current.setLength(0);
            }
        }
        return result.toString();
    }
}
