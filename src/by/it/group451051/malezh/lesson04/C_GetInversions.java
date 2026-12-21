package by.it.group451051.malezh.lesson04;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Рассчитать число инверсий одномерного массива.
Сложность алгоритма должна быть не хуже, чем O(n log n)
*/

public class C_GetInversions {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_GetInversions.class.getResourceAsStream("dataC.txt");
        C_GetInversions instance = new C_GetInversions();
        int result = instance.calc(stream);
        System.out.print(result);
    }

    int calc(InputStream stream) throws FileNotFoundException {
        Scanner scanner = new Scanner(stream);
        int n = scanner.nextInt();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = scanner.nextInt();
        }
        if (n <= 1) {
            return 0;
        }
        int[] buffer = new int[n];
        long inversions = sortAndCount(a, buffer, 0, n - 1);
        return (int) inversions;
    }

    private long sortAndCount(int[] a, int[] buffer, int left, int right) {
        if (left >= right) {
            return 0L;
        }
        int mid = left + (right - left) / 2;
        long count = sortAndCount(a, buffer, left, mid);
        count += sortAndCount(a, buffer, mid + 1, right);
        count += mergeAndCount(a, buffer, left, mid, right);
        return count;
    }

    private long mergeAndCount(int[] a, int[] buffer, int left, int mid, int right) {
        int i = left;
        int j = mid + 1;
        int k = left;
        long inversions = 0L;
        while (i <= mid && j <= right) {
            if (a[i] <= a[j]) {
                buffer[k++] = a[i++];
            } else {
                buffer[k++] = a[j++];
                // все оставшиеся элементы левой части [i..mid] строго больше a[j-1]
                inversions += (mid - i + 1);
            }
        }
        while (i <= mid) {
            buffer[k++] = a[i++];
        }
        while (j <= right) {
            buffer[k++] = a[j++];
        }
        System.arraycopy(buffer, left, a, left, right - left + 1);
        return inversions;
    }
}
