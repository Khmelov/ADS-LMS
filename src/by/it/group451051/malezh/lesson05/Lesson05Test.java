package by.it.group451051.malezh.lesson05;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Lesson05Test {

    @Test(timeout = 2000)
    public void checkA() throws Exception {
        InputStream inputStream = A_QSort.class.getResourceAsStream("dataA.txt");
        A_QSort instance = new A_QSort();
        int[] result = instance.getAccessory(inputStream);
        assertTrue("A failed", Arrays.equals(result, new int[]{1, 0, 0}));
    }

    @Test(timeout = 2000)
    public void checkA_boundariesAndReversed() throws Exception {
        String input = "3 5\n10 0\n-5 5\n5 5\n-5 0 5 10 11\n";
        assertArrayEquals(new int[]{1, 2, 3, 1, 0}, new A_QSort().getAccessory(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8))));
    }

    @Test(timeout = 2000)
    public void checkB() throws Exception {
        InputStream inputStream = B_CountSort.class.getResourceAsStream("dataB.txt");
        B_CountSort instance = new B_CountSort();
        int[] result = instance.countSort(inputStream);
        assertTrue("B failed", Arrays.equals(result, new int[]{2, 2, 3, 9, 9}));
    }

    @Test(timeout = 2000)
    public void checkB_edgeCases() throws Exception {
        assertArrayEquals(new int[]{10}, new B_CountSort().countSort(
                new ByteArrayInputStream("1\n10\n".getBytes(StandardCharsets.UTF_8))));
        assertArrayEquals(new int[]{1, 1, 2, 5, 10}, new B_CountSort().countSort(
                new ByteArrayInputStream("5\n10 1 5 2 1\n".getBytes(StandardCharsets.UTF_8))));
    }

    @Test(timeout = 2000)
    public void checkC() throws Exception {
        InputStream inputStream = C_QSortOptimized.class.getResourceAsStream("dataC.txt");
        C_QSortOptimized instance = new C_QSortOptimized();
        int[] result = instance.getAccessory2(inputStream);
        assertTrue("C failed", Arrays.equals(result, new int[]{1, 0, 0}));
    }

    @Test(timeout = 2000)
    public void checkC_heavyDuplicatesPerformance() throws Exception {
        int n = 50000;
        int m = 50000;
        StringBuilder sb = new StringBuilder();
        sb.append(n).append(' ').append(m).append('\n');
        for (int i = 0; i < n; i++) {
            sb.append("0 1000000\n");
        }
        for (int i = 0; i < m; i++) {
            sb.append(500).append(' ');
        }
        int[] res = new C_QSortOptimized().getAccessory2(
                new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8)));
        assertEquals(m, res.length);
        assertEquals(n, res[0]);
        assertEquals(n, res[m - 1]);
    }
}
