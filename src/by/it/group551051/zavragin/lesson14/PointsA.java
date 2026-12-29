package by.it.group551051.zavragin.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {

    private static int[] parent;
    private static int[] size;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int distance = scanner.nextInt();
        int n = scanner.nextInt();
        int[][] points = new int[n][3];
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < 3; k++) points[i][k] = scanner.nextInt();
            parent[i] = i;
            size[i] = 1;
        }
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                int[] a = points[i], b = points[j];
                if (Math.hypot(Math.hypot(a[0] - b[0], a[1] - b[1]), a[2] - b[2]) < distance) union(i, j);
            }
        print(n);
    }

    private static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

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

    // размеры кластеров по убыванию: такой порядок проверяет тест
    private static void print(int n) {
        int[] result = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++)
            if (find(i) == i) result[count++] = size[i];
        Arrays.sort(result, 0, count);
        StringBuilder out = new StringBuilder();
        for (int i = count - 1; i >= 0; i--) out.append(result[i]).append(i > 0 ? " " : "");
        System.out.println(out);
    }
}
