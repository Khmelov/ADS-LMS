package by.it.group551051.zavragin.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int[] parent;
    private static int[] size;
    private static int[] firstStep; // первый шаг с данной наибольшей высотой
    private static final int[] height = new int[3];
    private static int step;

    public static void main(String[] args) {
        int n = new Scanner(System.in).nextInt();
        int steps = (1 << n) - 1;
        parent = new int[steps];
        size = new int[steps];
        firstStep = new int[n + 1];
        Arrays.fill(firstStep, -1);
        height[0] = n;
        height[1] = 0;
        height[2] = 0;
        step = 0;

        move(n, 0, 1, 2);

        int[] result = new int[n + 1];
        int count = 0;
        for (int i = 0; i < steps; i++)
            if (find(i) == i) result[count++] = size[i];
        Arrays.sort(result, 0, count);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) out.append(i > 0 ? " " : "").append(result[i]);
        System.out.println(out);
    }

    private static void move(int n, int from, int to, int aux) {
        if (n == 0) return;
        move(n - 1, from, aux, to);
        height[from]--;
        height[to]++;
        register(Math.max(height[0], Math.max(height[1], height[2])));
        move(n - 1, aux, to, from);
    }

    private static void register(int max) {
        parent[step] = step;
        size[step] = 1;
        if (firstStep[max] < 0) firstStep[max] = step;
        else union(firstStep[max], step);
        step++;
    }

    // сокращение пути
    private static int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);
        return parent[x];
    }

    // объединение по размеру
    private static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }
}
