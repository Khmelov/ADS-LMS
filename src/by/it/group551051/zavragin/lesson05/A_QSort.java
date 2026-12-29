package by.it.group551051.zavragin.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

/*
Видеорегистраторы и площадь.
На площади установлена одна или несколько камер.
Известны данные о том, когда каждая из них включалась и выключалась (отрезки работы)
Известен список событий на площади (время начала каждого события).
Вам необходимо определить для каждого события сколько камер его записали.

В первой строке задано два целых числа:
    число включений камер (отрезки) 1<=n<=50000
    число событий (точки) 1<=m<=50000.

Следующие n строк содержат по два целых числа ai и bi (ai<=bi) -
координаты концов отрезков (время работы одной какой-то камеры).
Последняя строка содержит m целых чисел - координаты точек.
Все координаты не превышают 10E8 по модулю (!).

Точка считается принадлежащей отрезку, если она находится внутри него или на границе.

Для каждой точки в порядке их появления во вводе выведите,
скольким отрезкам она принадлежит.
    Sample Input:
    2 3
    0 5
    7 10
    1 6 11
    Sample Output:
    1 0 0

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
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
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
        int[] stops = new int[n];
        for (int i = 0; i < n; i++) {
            stops[i] = segments[i].stop;
        }
        quickSort(segments, 0, n - 1);  //по началам
        Arrays.sort(stops);             //по концам

        //число камер = (сколько включилось до точки) - (сколько уже выключилось)
        for (int i = 0; i < m; i++) {
            int x = points[i];
            int left = 0;
            int right = n;
            while (left < right) {      //число отрезков с start <= x
                int middle = (left + right) >>> 1;
                if (segments[middle].start <= x) {
                    left = middle + 1;
                } else {
                    right = middle;
                }
            }
            int started = left;
            left = 0;
            right = n;
            while (left < right) {      //число отрезков с stop < x
                int middle = (left + right) >>> 1;
                if (stops[middle] < x) {
                    left = middle + 1;
                } else {
                    right = middle;
                }
            }
            result[i] = started - left;
        }

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    //быстрая сортировка с 3-разбиением и случайным опорным элементом
    private void quickSort(Segment[] a, int from, int to) {
        if (from >= to) {
            return;
        }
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
        quickSort(a, from, less - 1);
        quickSort(a, greater + 1, to);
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
            //тут вообще-то лучше доделать конструктор на случай если
            //концы отрезков придут в обратном порядке
        }

        @Override
        public int compareTo(Segment o) {
            //по началу отрезка
            return Integer.compare(start, o.start);
        }
    }

}
