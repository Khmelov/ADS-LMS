package by.it.group551051.zavragin.lesson06;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Задача на программирование: наибольшая невозростающая подпоследовательность

Дано:
    целое число 1<=n<=1E5 ( ОБРАТИТЕ ВНИМАНИЕ НА РАЗМЕРНОСТЬ! )
    массив A[1…n] натуральных чисел, не превосходящих 2E9.

Необходимо:
    Выведите максимальное 1<=k<=n, для которого гарантированно найдётся
    подпоследовательность индексов i[1]<i[2]<…<i[k] <= длины k,
    для которой каждый элемент A[i[k]] не больше любого предыдущего
    т.е. для всех 1<=j<k, A[i[j]]>=A[i[j+1]].

    В первой строке выведите её длину k,
    во второй - её индексы i[1]<i[2]<…<i[k]
    соблюдая A[i[1]]>=A[i[2]]>= ... >=A[i[n]].

    (индекс начинается с 1)

Решить задачу МЕТОДАМИ ДИНАМИЧЕСКОГО ПРОГРАММИРОВАНИЯ

    Sample Input:
    5
    5 3 4 4 2

    Sample Output:
    4
    1 3 4 5
*/


public class C_LongNotUpSubSeq {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = B_LongDivComSubSeq.class.getResourceAsStream("dataC.txt");
        C_LongNotUpSubSeq instance = new C_LongNotUpSubSeq();
        instance.getNotUpSeqSize(stream); //длину и индексы печатает сам метод
    }

    int getNotUpSeqSize(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        //общая длина последовательности
        int n = scanner.nextInt();
        int[] m = new int[n];
        //читаем всю последовательность
        for (int i = 0; i < n; i++) {
            m[i] = scanner.nextInt();
        }
        //тут реализуйте логику задачи методами динамического программирования (!!!)
        int result = 0;
        //tail[k] - индекс наибольшего возможного последнего элемента
        //подпоследовательности длины k+1, prev - для восстановления ответа
        int[] tail = new int[n];
        int[] prev = new int[n];
        for (int i = 0; i < n; i++) {
            int left = 0;
            int right = result;
            while (left < right) {      //первая позиция, где хвост меньше m[i]
                int middle = (left + right) >>> 1;
                if (m[tail[middle]] >= m[i]) {
                    left = middle + 1;
                } else {
                    right = middle;
                }
            }
            prev[i] = left > 0 ? tail[left - 1] : -1;
            tail[left] = i;
            if (left == result) {
                result++;
            }
        }

        int[] indexes = new int[result];
        for (int i = tail[result - 1], k = result - 1; i >= 0; i = prev[i], k--) {
            indexes[k] = i + 1;
        }
        StringBuilder sb = new StringBuilder();
        for (int index : indexes) {
            sb.append(index).append(' ');
        }
        System.out.println(result);
        System.out.println(sb.toString().trim());

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

}