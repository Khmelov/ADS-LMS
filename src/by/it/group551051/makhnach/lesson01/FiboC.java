package by.it.group551051.makhnach.lesson01;

/*
 * Даны целые числа 1<=n<=1E18 и 2<=m<=1E5,
 * необходимо найти остаток от деления n-го числа Фибоначчи на m
 * время расчета должно быть не более 2 секунд
 */

import java.util.ArrayList;
import java.util.List;

public class FiboC {

    private long startTime = System.currentTimeMillis();

    public static void main(String[] args) {
        FiboC fibo = new FiboC();
        int n = 55555;
        int m = 1000;
        System.out.printf("fasterC(%d)=%d \n\t time=%d \n\n", n, fibo.fasterC(n, m), fibo.time());
    }

    private long time() {
        return System.currentTimeMillis() - startTime;
    }

    long fasterC(long n, int m) {
        //Интуитивно найти решение не всегда просто и
        //возможно потребуется дополнительный поиск информации
        if (n <= 1) {
            return n % m;
        }

        List<Integer> pisano = new ArrayList<>();
        pisano.add(0);
        pisano.add(1);

        int prev = 0;
        int curr = 1;

        // Длина периода Пизано не превышает 6 * m
        for (int i = 0; i < m * 6; i++) {
            int next = (prev + curr) % m;
            prev = curr;
            curr = next;

            // Если снова встретили начало периода (0, 1)
            if (prev == 0 && curr == 1) {
                // Последний добавленный элемент был 0, его нужно исключить из длины периода
                int periodLength = pisano.size() - 1;
                return pisano.get((int) (n % periodLength));
            }

            pisano.add(curr);
        }

        // На случай, если n меньше длины периода
        return pisano.get((int) n);
    }


}

