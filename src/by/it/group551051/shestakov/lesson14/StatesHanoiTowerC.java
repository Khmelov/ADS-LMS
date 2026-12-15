package by.it.a_khmelev.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int[] parent;
    private static int[] size;
    private static int[] representative;
    private static int[] heights = new int[3];
    private static int step;

    private static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    private static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) return;
        if (size[ra] < size[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    private static void hanoi(int disks, int from, int to, int aux) {
        if (disks == 0) return;
        hanoi(disks - 1, from, aux, to);
        heights[from]--;
        heights[to]++;
        int max = Math.max(heights[0], Math.max(heights[1], heights[2]));
        if (representative[max] == -1) {
            representative[max] = step;
        } else {
            union(step, representative[max]);
        }
        step++;
        hanoi(disks - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n = scanner.nextInt();
        int total = (1 << n) - 1;
        parent = new int[total];
        size = new int[total];
        for (int i = 0; i < total; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        representative = new int[n + 1];
        for (int i = 0; i <= n; i++) representative[i] = -1;
        heights[0] = n;
        heights[1] = 0;
        heights[2] = 0;
        step = 0;
        hanoi(n, 0, 1, 2);

        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            if (parent[i] == i) result.add(size[i]);
        }
        Collections.sort(result);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < result.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(result.get(i));
        }
        System.out.println(sb);
    }
}
