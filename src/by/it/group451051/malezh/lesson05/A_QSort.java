package by.it.group451051.malezh.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

/*
Видеорегистраторы и площадь.
Для каждой точки определите, скольким отрезкам она принадлежит (включая границы).
*/

public class A_QSort {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = A_QSort.class.getResourceAsStream("dataA.txt");
        A_QSort instance = new A_QSort();
        int[] result = instance.getAccessory(stream);
        for (int index : result) {
            System.out.print(index + " ");
        }
    }

    int[] getAccessory(InputStream stream) throws FileNotFoundException {
        Scanner scanner = new Scanner(stream);
        int n = scanner.nextInt();
        Segment[] segments = new Segment[n];
        int m = scanner.nextInt();
        int[] points = new int[m];
        int[] result = new int[m];

        int[] starts = new int[n];
        int[] stops = new int[n];
        for (int i = 0; i < n; i++) {
            segments[i] = new Segment(scanner.nextInt(), scanner.nextInt());
            starts[i] = segments[i].start;
            stops[i] = segments[i].stop;
        }
        for (int i = 0; i < m; i++) {
            points[i] = scanner.nextInt();
        }

        if (n > 1) {
            quickSortSegments(segments, 0, n - 1);
            quickSortInts(starts, 0, n - 1);
            quickSortInts(stops, 0, n - 1);
        }

        // точка покрывается отрезком [s, e] <=> (s <= p) и (e >= p)
        // количество = (число start <= p) - (число stop < p)
        for (int i = 0; i < m; i++) {
            int p = points[i];
            result[i] = upperBound(starts, p) - lowerBound(stops, p);
        }
        return result;
    }

    private void quickSortSegments(Segment[] arr, int left, int right) {
        if (left >= right) {
            return;
        }
        int pivotIndex = ThreadLocalRandom.current().nextInt(left, right + 1);
        Segment pivot = arr[pivotIndex];
        swap(arr, left, pivotIndex);
        int lt = left;
        int gt = right;
        int i = left + 1;
        while (i <= gt) {
            int cmp = arr[i].compareTo(pivot);
            if (cmp < 0) {
                swap(arr, lt++, i++);
            } else if (cmp > 0) {
                swap(arr, i, gt--);
            } else {
                i++;
            }
        }
        quickSortSegments(arr, left, lt - 1);
        quickSortSegments(arr, gt + 1, right);
    }

    private void quickSortInts(int[] arr, int left, int right) {
        if (left >= right) {
            return;
        }
        int pivotIndex = ThreadLocalRandom.current().nextInt(left, right + 1);
        int pivot = arr[pivotIndex];
        swap(arr, left, pivotIndex);
        int lt = left;
        int gt = right;
        int i = left + 1;
        while (i <= gt) {
            if (arr[i] < pivot) {
                swap(arr, lt++, i++);
            } else if (arr[i] > pivot) {
                swap(arr, i, gt--);
            } else {
                i++;
            }
        }
        quickSortInts(arr, left, lt - 1);
        quickSortInts(arr, gt + 1, right);
    }

    private int upperBound(int[] arr, int target) {
        int left = 0;
        int right = arr.length;
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (arr[mid] <= target) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }
        return left;
    }

    private int lowerBound(int[] arr, int target) {
        int left = 0;
        int right = arr.length;
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (arr[mid] < target) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }
        return left;
    }

    private void swap(Segment[] arr, int i, int j) {
        Segment tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }

    private void swap(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }

    private static class Segment implements Comparable<Segment> {
        int start;
        int stop;

        Segment(int start, int stop) {
            if (start <= stop) {
                this.start = start;
                this.stop = stop;
            } else {
                this.start = stop;
                this.stop = start;
            }
        }

        @Override
        public int compareTo(Segment o) {
            int cmp = Integer.compare(this.start, o.start);
            return cmp != 0 ? cmp : Integer.compare(this.stop, o.stop);
        }
    }
}
