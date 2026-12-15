package by.it.group551051.makhnach.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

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
        if (n > 1) {
            int[] stackLeft = new int[n];
            int[] stackRight = new int[n];
            int sp = 0;
            stackLeft[sp] = 0;
            stackRight[sp] = n - 1;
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
                Segment pivot = segments[left + (right - left) / 2];

                while (i <= j) {
                    while (segments[i].compareTo(pivot) < 0) {
                        i++;
                    }
                    while (segments[j].compareTo(pivot) > 0) {
                        j--;
                    }
                    if (i <= j) {
                        Segment tmp = segments[i];
                        segments[i] = segments[j];
                        segments[j] = tmp;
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

        for (int i = 0; i < m; i++) {
            int p = points[i];
            int left = 0;
            int right = n - 1;

            while (left <= right) {
                int mid = left + (right - left) / 2;
                if (segments[mid].start <= p) {
                    left = mid + 1;
                } else {
                    right = mid - 1;
                }
            }

            int count = 0;
            for (int j = right; j >= 0; j--) {
                if (segments[j].stop >= p) {
                    count++;
                }
            }
            result[i] = count;
        }

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    //отрезок
    private class Segment implements Comparable {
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
        public int compareTo(Object o) {
            Segment other = (Segment) o;
            if (this.start != other.start) {
                return Integer.compare(this.start, other.start);
            }
            return Integer.compare(this.stop, other.stop);
        }
    }

}
