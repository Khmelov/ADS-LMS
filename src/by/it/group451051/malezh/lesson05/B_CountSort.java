package by.it.group451051.malezh.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Первая строка содержит число 1<=n<=10000, вторая - n натуральных чисел, не превышающих 10.
Выведите упорядоченную по неубыванию последовательность этих чисел за время O(n).
*/

public class B_CountSort {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = B_CountSort.class.getResourceAsStream("dataB.txt");
        B_CountSort instance = new B_CountSort();
        int[] result = instance.countSort(stream);
        for (int index : result) {
            System.out.print(index + " ");
        }
    }

    int[] countSort(InputStream stream) throws FileNotFoundException {
        Scanner scanner = new Scanner(stream);
        int n = scanner.nextInt();
        int[] points = new int[n];
        for (int i = 0; i < n; i++) {
            points[i] = scanner.nextInt();
        }
        if (n <= 1) {
            return points;
        }

        int min = points[0];
        int max = points[0];
        for (int value : points) {
            if (value < min) min = value;
            if (value > max) max = value;
        }

        int[] counts = new int[max - min + 1];
        for (int value : points) {
            counts[value - min]++;
        }

        int idx = 0;
        for (int val = 0; val < counts.length; val++) {
            int freq = counts[val];
            int actual = val + min;
            while (freq-- > 0) {
                points[idx++] = actual;
            }
        }
        return points;
    }
}
