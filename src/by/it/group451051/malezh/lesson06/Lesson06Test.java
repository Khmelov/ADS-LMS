package by.it.group451051.malezh.lesson06;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Lesson06Test {

    @Test(timeout = 2000)
    public void checkA() throws Exception {
        InputStream inputStream = A_LIS.class.getResourceAsStream("dataA.txt");
        A_LIS instance = new A_LIS();
        int result = instance.getSeqSize(inputStream);
        assertEquals("A failed", 3, result);
    }

    @Test(timeout = 2000)
    public void checkA_edgeCases() throws Exception {
        assertEquals(1, new A_LIS().getSeqSize(
                new ByteArrayInputStream("5\n5 5 5 5 5\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(1, new A_LIS().getSeqSize(
                new ByteArrayInputStream("4\n9 7 5 1\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(4, new A_LIS().getSeqSize(
                new ByteArrayInputStream("4\n1 2 3 2000000000\n".getBytes(StandardCharsets.UTF_8))));
    }

    @Test(timeout = 2000)
    public void checkB() throws Exception {
        InputStream inputStream = B_LongDivComSubSeq.class.getResourceAsStream("dataB.txt");
        B_LongDivComSubSeq instance = new B_LongDivComSubSeq();
        int result = instance.getDivSeqSize(inputStream);
        assertEquals("B failed", 3, result);
    }

    @Test(timeout = 2000)
    public void checkB_edgeCases() throws Exception {
        assertEquals(1, new B_LongDivComSubSeq().getDivSeqSize(
                new ByteArrayInputStream("4\n5 7 11 13\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(4, new B_LongDivComSubSeq().getDivSeqSize(
                new ByteArrayInputStream("4\n1 2 4 8\n".getBytes(StandardCharsets.UTF_8))));
    }

    @Test(timeout = 1000)
    public void checkC() throws Exception {
        InputStream inputStream = C_LongNotUpSubSeq.class.getResourceAsStream("dataC.txt");
        C_LongNotUpSubSeq instance = new C_LongNotUpSubSeq();
        int result = instance.getNotUpSeqSize(inputStream);
        assertEquals("C failed", 4, result);
        assertArrayEquals(new int[]{1, 3, 4, 5}, instance.getLastIndices());
    }

    @Test(timeout = 1000)
    public void checkC_performanceAndEdges() throws Exception {
        assertEquals(5, new C_LongNotUpSubSeq().getNotUpSeqSize(
                new ByteArrayInputStream("5\n4 4 4 4 4\n".getBytes(StandardCharsets.UTF_8))));
        assertEquals(1, new C_LongNotUpSubSeq().getNotUpSeqSize(
                new ByteArrayInputStream("5\n1 2 3 4 5\n".getBytes(StandardCharsets.UTF_8))));

        int n = 100000;
        StringBuilder sb = new StringBuilder();
        sb.append(n).append('\n');
        for (int i = n; i >= 1; i--) {
            sb.append(i).append(' ');
        }
        assertTrue(new C_LongNotUpSubSeq().getNotUpSeqSize(
                new ByteArrayInputStream(sb.toString().getBytes(StandardCharsets.UTF_8))) == n);
    }
}
