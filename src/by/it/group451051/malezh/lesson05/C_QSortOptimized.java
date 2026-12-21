package by.it.group451051.malezh.lesson05;

import java.io.BufferedInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.concurrent.ThreadLocalRandom;

/*
Видеорегистраторы и площадь 2.
1) Оптимизированная быстрая сортировка на месте:
   - 3-разбиение (меньше, равно, больше)
   - элиминация хвостовой рекурсии (рекурсия только в меньшую часть -> стек O(log n))
2) Бинарный поиск отрезков для каждой точки.
*/

public class C_QSortOptimized {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_QSortOptimized.class.getResourceAsStream("dataC.txt");
        C_QSortOptimized instance = new C_QSortOptimized();
        int[] result = instance.getAccessory2(stream);
        for (int index : result) {
            System.out.print(index + " ");
        }
    }

    int[] getAccessory2(InputStream stream) throws FileNotFoundException {
        BufferedInputStream in = new BufferedInputStream(stream);
        int n = nextInt(in);
        Segment[] segments = new Segment[n];
        int m = nextInt(in);
        int[] points = new int[m];
        int[] result = new int[m];

        int[] stops = new int[n];
        for (int i = 0; i < n; i++) {
            segments[i] = new Segment(nextInt(in), nextInt(in));
            stops[i] = segments[i].stop;
        }
        for (int i = 0; i < m; i++) {
            points[i] = nextInt(in);
        }

        if (n > 1) {
            quickSortSegments(segments, 0, n - 1);
            quickSortInts(stops, 0, n - 1);
        }

        // бинарный поиск по отсортированным началам segments и концам stops
        // гарантирует O((n + m) log n) даже при всех пересекающихся отрезках
        for (int i = 0; i < m; i++) {
            int p = points[i];
            int startedCount = upperBoundSegments(segments, p);
            int endedBeforeCount = lowerBound(stops, p);
            result[i] = startedCount - endedBeforeCount;
        }
        return result;
    }

    private int nextInt(BufferedInputStream in) {
        try {
            int c = in.read();
            while (c <= 32) {
                if (c == -1) {
                    throw new IllegalStateException("Unexpected end of input");
                }
                c = in.read();
            }
            int sign = 1;
            if (c == '-') {
                sign = -1;
                c = in.read();
            } else if (c == '+') {
                c = in.read();
            }
            long value = 0L;
            while (c > 32) {
                value = value * 10L + (c - '0');
                c = in.read();
            }
            return (int) (value * sign);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void quickSortSegments(Segment[] arr, int left, int right) {
        while (left < right) {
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

            // рекурсия только в меньшую часть (элиминация хвостовой рекурсии)
            if (lt - left < right - gt) {
                quickSortSegments(arr, left, lt - 1);
                left = gt + 1;
            } else {
                quickSortSegments(arr, gt + 1, right);
                right = lt - 1;
            }
        }
    }

    private void quickSortInts(int[] arr, int left, int right) {
        while (left < right) {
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

            if (lt - left < right - gt) {
                quickSortInts(arr, left, lt - 1);
                left = gt + 1;
            } else {
                quickSortInts(arr, gt + 1, right);
                right = lt - 1;
            }
        }
    }

    private int upperBoundSegments(Segment[] segments, int point) {
        int left = 0;
        int right = segments.length;
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (segments[mid].start <= point) {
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
