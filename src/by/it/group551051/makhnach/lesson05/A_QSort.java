package by.it.group551051.makhnach.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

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
            int start = scanner.nextInt();
            int stop = scanner.nextInt();
            segments[i] = new Segment(start, stop);
        }
        //читаем точки
        for (int i = 0; i < m; i++) {
            points[i] = scanner.nextInt();
        }
        //тут реализуйте логику задачи с применением быстрой сортировки
        //в классе отрезка Segment реализуйте нужный для этой задачи компаратор
        int totalEvents = 2 * n + m;
        int[] coords = new int[totalEvents];
        int[] types = new int[totalEvents];        // -1: начало, 0: точка, +1: конец
        int[] pointIndices = new int[totalEvents]; // индекс точки для type == 0
        int[] order = new int[totalEvents];

        int pos = 0;
        for (int i = 0; i < n; i++) {
            coords[pos] = segments[i].start;
            types[pos] = -1;
            pointIndices[pos] = -1;
            order[pos] = pos;
            pos++;

            coords[pos] = segments[i].stop;
            types[pos] = 1;
            pointIndices[pos] = -1;
            order[pos] = pos;
            pos++;
        }
        for (int i = 0; i < m; i++) {
            coords[pos] = points[i];
            types[pos] = 0;
            pointIndices[pos] = i;
            order[pos] = pos;
            pos++;
        }

        // Итеративная быстрая сортировка массива индексов order
        if (totalEvents > 1) {
            int[] stackLeft = new int[totalEvents];
            int[] stackRight = new int[totalEvents];
            int sp = 0;
            stackLeft[sp] = 0;
            stackRight[sp] = totalEvents - 1;
            sp++;

            while (sp > 0) {
                sp--;
                int left = stackLeft[sp];
                int right = stackRight[sp];
                if (left >= right) {
                    continue;
                }

                int i = left;
                int j = right;
                int pivotIdx = order[left + (right - left) / 2];
                int pivotCoord = coords[pivotIdx];
                int pivotType = types[pivotIdx];

                while (i <= j) {
                    while (coords[order[i]] < pivotCoord
                            || (coords[order[i]] == pivotCoord && types[order[i]] < pivotType)) {
                        i++;
                    }
                    while (coords[order[j]] > pivotCoord
                            || (coords[order[j]] == pivotCoord && types[order[j]] > pivotType)) {
                        j--;
                    }
                    if (i <= j) {
                        int tmp = order[i];
                        order[i] = order[j];
                        order[j] = tmp;
                        i++;
                        j--;
                    }
                }

                if (left < j) {
                    stackLeft[sp] = left;
                    stackRight[sp] = j;
                    sp++;
                }
                if (i < right) {
                    stackLeft[sp] = i;
                    stackRight[sp] = right;
                    sp++;
                }
            }
        }

        // Проходим по отсортированным событиям и считаем активные отрезки
        int active = 0;
        for (int k = 0; k < totalEvents; k++) {
            int ev = order[k];
            if (types[ev] == -1) {
                active++;
            } else if (types[ev] == 1) {
                active--;
            } else {
                result[pointIndices[ev]] = active;
            }
        }
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    //отрезок
    private class Segment implements Comparable<Segment> {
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
            if (this.start != o.start) {
                return Integer.compare(this.start, o.start);
            }
            return Integer.compare(this.stop, o.stop);
        }
    }

}
