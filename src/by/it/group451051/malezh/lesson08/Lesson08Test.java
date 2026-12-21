package by.it.group451051.malezh.lesson08;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

public class Lesson08Test {

    @Test(timeout = 2000)
    public void A() throws Exception {
        InputStream stream = A_Knapsack.class.getResourceAsStream("dataA.txt");
        assertEquals("A failed", 14, new A_Knapsack().getMaxWeight(stream));
    }

    @Test(timeout = 2000)
    public void A_edgeCases() throws Exception {
        assertEquals(10, new A_Knapsack().getMaxWeight(
                new ByteArrayInputStream("10 3\n1 4 8\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(0, new A_Knapsack().getMaxWeight(
                new ByteArrayInputStream("10 2\n11 20\n".getBytes(StandardCharsets.UTF_8))));
    }

    @Test(timeout = 2000)
    public void B() throws Exception {
        InputStream stream = B_Knapsack.class.getResourceAsStream("dataB.txt");
        assertEquals("B failed", 9, new B_Knapsack().getMaxWeight(stream));
    }

    @Test(timeout = 2000)
    public void B_edgeCases() throws Exception {
        assertEquals(10, new B_Knapsack().getMaxWeight(
                new ByteArrayInputStream("15 3\n2 8 16\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(0, new B_Knapsack().getMaxWeight(
                new ByteArrayInputStream("5 2\n6 7\n".getBytes(StandardCharsets.UTF_8))));
    }

    @Test(timeout = 2000)
    public void C() throws Exception {
        InputStream stream = C_Stairs.class.getResourceAsStream("dataC.txt");
        assertEquals("C failed", 3, new C_Stairs().getMaxSum(stream));
    }

    @Test(timeout = 2000)
    public void C_edgeCases() throws Exception {
        assertEquals(3, new C_Stairs().getMaxSum(
                new ByteArrayInputStream("2\n1 2\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(1, new C_Stairs().getMaxSum(
                new ByteArrayInputStream("2\n2 -1\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(-5, new C_Stairs().getMaxSum(
                new ByteArrayInputStream("1\n-5\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(-4, new C_Stairs().getMaxSum(
                new ByteArrayInputStream("3\n-1 -2 -3\n".getBytes(StandardCharsets.UTF_8))));
    }
}
