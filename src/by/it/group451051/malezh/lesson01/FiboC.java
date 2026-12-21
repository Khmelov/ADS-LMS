package by.it.group451051.malezh.lesson01;

/*
 * Даны целые числа 1<=n<=1E18 и 2<=m<=1E5,
 * необходимо найти остаток от деления n-го числа Фибоначчи на m
 * время расчета должно быть не более 2 секунд
 */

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
        //вычисление периода Пизано для модуля m: длина периода не превышает 6 * m
        if (m <= 1) {
            return 0L;
        }
        if (n <= 1) {
            return n % m;
        }

        long prev = 0L;
        long curr = 1L;
        long period = 0L;
        long maxSteps = (long) m * 6L + 2L;
        for (long i = 0L; i < maxSteps; i++) {
            long next = (prev + curr) % m;
            prev = curr;
            curr = next;
            if (prev == 0L && curr == 1L) {
                period = i + 1L;
                break;
            }
        }

        long reduced = (period > 0L) ? (n % period) : n;
        if (reduced <= 1L) {
            return reduced;
        }

        prev = 0L;
        curr = 1L;
        for (long i = 2L; i <= reduced; i++) {
            long next = (prev + curr) % m;
            prev = curr;
            curr = next;
        }
        return curr;
    }
}
