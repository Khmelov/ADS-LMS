package by.it.group551051.zavragin.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

/*
Видеорегистраторы и площадь 2.
Условие то же что и в задаче А.

        По сравнению с задачей A доработайте алгоритм так, чтобы
        1) он оптимально использовал время и память:
            - за стек отвечает элиминация хвостовой рекурсии
            - за сам массив отрезков - сортировка на месте
            - рекурсивные вызовы должны проводиться на основе 3-разбиения

        2) при поиске подходящих отрезков для точки реализуйте метод бинарного поиска
        для первого отрезка решения, а затем найдите оставшуюся часть решения
        (т.е. отрезков, подходящих для точки, может быть много)

    Sample Input:
    2 3
    0 5
    7 10
    1 6 11
    Sample Output:
    1 0 0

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
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!! НАЧАЛО ЗАДАЧИ !!!!!!!!!!!!!!!!!!!!!!!!!
        //число отрезков отсортированного массива
        int n = scanner.nextInt();
        Segment[] segments = new Segment[n];
        //число точек
        int m = scanner.nextInt();
        int[] points = new int[m];
        int[] result = new int[m];

        //читаем сами отрезки
        for (int i = 0; i < n; i++) {
            //читаем начало и конец каждого отрезка
            segments[i] = new Segment(scanner.nextInt(), scanner.nextInt());
        }
        //читаем точки
        for (int i = 0; i < m; i++) {
            points[i] = scanner.nextInt();
        }
        //тут реализуйте логику задачи с применением быстрой сортировки
        //в классе отрезка Segment реализуйте нужный для этой задачи компаратор
        quickSort(segments, 0, n - 1);

        //maxStop[i] - самый правый конец среди отрезков 0..i, не убывает
        int[] maxStop = new int[n];
        for (int i = 0; i < n; i++) {
            maxStop[i] = i == 0 ? segments[i].stop : Math.max(maxStop[i - 1], segments[i].stop);
        }

        for (int i = 0; i < m; i++) {
            int x = points[i];
            //бинарным поиском находим первый подходящий отрезок
            int left = 0;
            int right = n;
            while (left < right) {
                int middle = (left + right) >>> 1;
                if (maxStop[middle] < x) {
                    left = middle + 1;
                } else {
                    right = middle;
                }
            }
            //остальные лежат правее, пока start <= x
            for (int j = left; j < n && segments[j].start <= x; j++) {
                if (segments[j].stop >= x) {
                    result[i]++;
                }
            }
        }

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    //быстрая сортировка на месте: 3-разбиение и элиминация хвостовой рекурсии
    private void quickSort(Segment[] a, int from, int to) {
        while (from < to) {
            Segment pivot = a[ThreadLocalRandom.current().nextInt(from, to + 1)];
            int less = from;
            int i = from;
            int greater = to;
            while (i <= greater) {
                int cmp = a[i].compareTo(pivot);
                if (cmp < 0) {
                    swap(a, less++, i++);
                } else if (cmp > 0) {
                    swap(a, i, greater--);
                } else {
                    i++;
                }
            }
            //рекурсия только в меньшую часть, большую обрабатываем в цикле
            if (less - from < to - greater) {
                quickSort(a, from, less - 1);
                from = greater + 1;
            } else {
                quickSort(a, greater + 1, to);
                to = less - 1;
            }
        }
    }

    private void swap(Segment[] a, int i, int j) {
        Segment tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    //отрезок
    private class Segment implements Comparable<Segment> {
        int start;
        int stop;

        Segment(int start, int stop) {
            this.start = Math.min(start, stop);
            this.stop = Math.max(start, stop);
        }

        @Override
        public int compareTo(Segment o) {
            //по началу, при равенстве по концу
            int byStart = Integer.compare(start, o.start);
            return byStart != 0 ? byStart : Integer.compare(stop, o.stop);
        }
    }

}
