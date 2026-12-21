package by.it.group451051.malezh.lesson03;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Lesson03Test {

    @Test(timeout = 2000)
    public void checkA() throws Exception {
        InputStream inputStream = A_Huffman.class.getResourceAsStream("dataA.txt");
        A_Huffman instance = new A_Huffman();
        String result = instance.encode(inputStream);
        boolean ok = result.equals("01001100100111");
        assertTrue("A failed", ok);
    }

    @Test(timeout = 2000)
    public void checkA_singleCharAndRepeatCall() throws Exception {
        A_Huffman instance = new A_Huffman();
        assertEquals("0", instance.encode(
                new ByteArrayInputStream("a".getBytes(StandardCharsets.UTF_8))));
        assertEquals("0000", instance.encode(
                new ByteArrayInputStream("zzzz".getBytes(StandardCharsets.UTF_8))));
        assertEquals("01001100100111", instance.encode(
                new ByteArrayInputStream("abacabad".getBytes(StandardCharsets.UTF_8))));
    }

    @Test(timeout = 2000)
    public void checkB() throws Exception {
        InputStream inputStream = B_Huffman.class.getResourceAsStream("dataB.txt");
        B_Huffman instance = new B_Huffman();
        String result = instance.decode(inputStream);
        boolean ok = result.equals("abacabad");
        assertTrue("B failed", ok);
    }

    @Test(timeout = 2000)
    public void checkB_singleChar() throws Exception {
        String single = "1 1\na: 0\n0\n";
        assertEquals("a", new B_Huffman().decode(
                new ByteArrayInputStream(single.getBytes(StandardCharsets.UTF_8))));
    }

    @Test(timeout = 2000)
    public void checkC() throws Exception {
        InputStream inputStream = C_HeapMax.class.getResourceAsStream("dataC.txt");
        C_HeapMax instance = new C_HeapMax();
        Long res = instance.findMaxValue(inputStream);
        boolean ok = (res == 500);
        assertTrue("C failed", ok);
    }

    @Test(timeout = 2000)
    public void checkC_emptyAndDuplicates() throws Exception {
        String emptyExtract = "2\nExtractMax\nInsert 42\n";
        assertEquals(Long.valueOf(0L), new C_HeapMax().findMaxValue(
                new ByteArrayInputStream(emptyExtract.getBytes(StandardCharsets.UTF_8))));

        String dups = "7\nInsert 10\nInsert 100\nInsert 100\nExtractMax\nInsert 50\nExtractMax\nExtractMax\n";
        assertEquals(Long.valueOf(100L), new C_HeapMax().findMaxValue(
                new ByteArrayInputStream(dups.getBytes(StandardCharsets.UTF_8))));
    }
}
