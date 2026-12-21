package by.it.group451051.malezh.lesson02;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Lesson02Test {

    @Test(timeout = 2000)
    public void checkA_videoRegistrator() {
        A_VideoRegistrator instance = new A_VideoRegistrator();
        double[] events = new double[]{1, 1.1, 1.6, 2.2, 2.4, 2.7, 3.9, 8.1, 9.1, 5.5, 3.7};
        List<Double> starts = instance.calcStartTimes(events, 1);
        boolean ok = starts.toString().equals("[1.0, 2.2, 3.7, 5.5, 8.1]");
        assertTrue("A_VideoRegistrator failed", ok);
    }

    @Test(timeout = 2000)
    public void checkA_edgeCases() {
        A_VideoRegistrator instance = new A_VideoRegistrator();
        assertTrue(instance.calcStartTimes(new double[]{}, 1.0).isEmpty());
        assertEquals(List.of(5.0), instance.calcStartTimes(new double[]{5.0}, 1.0));
        double[] boundary = new double[]{3.0, 1.0, 2.0};
        double[] snapshot = Arrays.copyOf(boundary, boundary.length);
        assertEquals(List.of(1.0, 3.0), instance.calcStartTimes(boundary, 1.0));
        assertTrue(Arrays.equals(snapshot, boundary));
    }

    @Test(timeout = 2000)
    public void checkB_sheduler() {
        B_Sheduler instance = new B_Sheduler();
        B_Sheduler.Event[] events = {new B_Sheduler.Event(0, 3), new B_Sheduler.Event(0, 1), new B_Sheduler.Event(1, 2), new B_Sheduler.Event(3, 5),
                new B_Sheduler.Event(1, 3), new B_Sheduler.Event(1, 3), new B_Sheduler.Event(1, 3), new B_Sheduler.Event(3, 6),
                new B_Sheduler.Event(2, 7), new B_Sheduler.Event(2, 3), new B_Sheduler.Event(2, 7), new B_Sheduler.Event(7, 9),
                new B_Sheduler.Event(3, 5), new B_Sheduler.Event(2, 4), new B_Sheduler.Event(2, 3), new B_Sheduler.Event(3, 7),
                new B_Sheduler.Event(4, 5), new B_Sheduler.Event(6, 7), new B_Sheduler.Event(6, 9), new B_Sheduler.Event(7, 9),
                new B_Sheduler.Event(8, 9), new B_Sheduler.Event(4, 6), new B_Sheduler.Event(8, 10), new B_Sheduler.Event(7, 10)
        };

        List<B_Sheduler.Event> starts = instance.calcStartTimes(events, 0, 10);
        boolean ok = starts.toString().equals("[(0:1), (1:2), (2:3), (3:5), (6:7), (7:9)]");
        assertTrue("B_Sheduler failed", ok);
    }

    @Test(timeout = 2000)
    public void checkB_edgeCases() {
        B_Sheduler instance = new B_Sheduler();
        assertTrue(instance.calcStartTimes(new B_Sheduler.Event[]{}, 0, 10).isEmpty());
        B_Sheduler.Event[] outOfRange = {
                new B_Sheduler.Event(-2, 1),
                new B_Sheduler.Event(2, 4),
                new B_Sheduler.Event(4, 6),
                new B_Sheduler.Event(5, 11)
        };
        assertEquals("[(2:4), (4:6)]", instance.calcStartTimes(outOfRange, 0, 10).toString());
    }

    @Test(timeout = 2000)
    public void checkC_greedyKnapsack() throws Exception {
        InputStream inputStream = C_GreedyKnapsack.class.getResourceAsStream("greedyKnapsack.txt");
        double costFinal = new C_GreedyKnapsack().calc(inputStream);
        assertEquals("C_GreedyKnapsack failed", 200.0, costFinal, 1e-9);
    }

    @Test(timeout = 2000)
    public void checkC_edgeCases() throws Exception {
        String dataZeroCap = "2 0\n100 10\n200 20\n";
        assertEquals(0.0, new C_GreedyKnapsack().calc(
                new ByteArrayInputStream(dataZeroCap.getBytes(StandardCharsets.UTF_8))), 1e-9);

        String dataFitAll = "2 100\n100 10\n200 20\n";
        assertEquals(300.0, new C_GreedyKnapsack().calc(
                new ByteArrayInputStream(dataFitAll.getBytes(StandardCharsets.UTF_8))), 1e-9);

        String dataZeroWeight = "2 10\n50 0\n100 20\n";
        assertEquals(100.0, new C_GreedyKnapsack().calc(
                new ByteArrayInputStream(dataZeroWeight.getBytes(StandardCharsets.UTF_8))), 1e-9);
    }
}
