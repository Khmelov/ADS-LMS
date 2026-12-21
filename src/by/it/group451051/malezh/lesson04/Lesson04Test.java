package by.it.group451051.malezh.lesson04;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Lesson04Test {

    @Test(timeout = 2000)
    public void checkA() throws Exception {
        InputStream inputStream = A_BinaryFind.class.getResourceAsStream("dataA.txt");
        A_BinaryFind instance = new A_BinaryFind();
        int[] result = instance.findIndex(inputStream);
        StringBuilder sb = new StringBuilder();
        for (int index : result) {
            sb.append(index).append(" ");
        }
        boolean ok = sb.toString().trim().equals("3 1 -1 1 -1");
        assertTrue("A failed", ok);
    }

    @Test(timeout = 2000)
    public void checkA_edgeCases() throws Exception {
        String input = "1 42\n3 41 42 43\n";
        assertArrayEquals(new int[]{-1, 1, -1}, new A_BinaryFind().findIndex(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))));
    }

    @Test(timeout = 2000)
    public void checkB() throws Exception {
        InputStream inputStream = B_MergeSort.class.getResourceAsStream("dataB.txt");
        B_MergeSort instance = new B_MergeSort();
        int[] result = instance.getMergeSort(inputStream);
        boolean ok = result.length > 3;
        int[] test = new int[result.length];
        System.arraycopy(result, 0, test, 0, result.length);
        Arrays.sort(test);
        for (int i = 0; i < result.length; i++) {
            ok = ok && (result[i] == test[i]);
        }
        assertTrue("B failed", ok);
    }

    @Test(timeout = 2000)
    public void checkB_edgeCasesAndPerformance() throws Exception {
        assertArrayEquals(new int[]{7}, new B_MergeSort().getMergeSort(
                new ByteArrayInputStream("1\n7\n".getBytes(StandardCharsets.UTF_8))));

        StringBuilder sb = new StringBuilder("10000\n");
        for (int i = 10000; i >= 1; i--) {
            sb.append(i).append(' ');
        }
        int[] sorted = new B_MergeSort().getMergeSort(
                new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8)));
        assertEquals(1, sorted[0]);
        assertEquals(10000, sorted[9999]);
    }

    @Test(timeout = 2000)
    public void checkC() throws Exception {
        InputStream inputStream = C_GetInversions.class.getResourceAsStream("dataC.txt");
        C_GetInversions instance = new C_GetInversions();
        int result = instance.calc(inputStream);
        assertEquals("C failed", 2, result);
    }

    @Test(timeout = 2000)
    public void checkC_edgeCases() throws Exception {
        assertEquals(0, new C_GetInversions().calc(
                new ByteArrayInputStream("5\n1 2 3 4 5\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(0, new C_GetInversions().calc(
                new ByteArrayInputStream("4\n7 7 7 7\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(10, new C_GetInversions().calc(
                new ByteArrayInputStream("5\n5 4 3 2 1\n".getBytes(StandardCharsets.UTF_8))));
    }
}
