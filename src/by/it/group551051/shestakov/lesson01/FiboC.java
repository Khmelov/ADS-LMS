package by.it.a_khmelev.lesson01;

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
        //Интуитивно найти решение не всегда просто и
        //возможно потребуется дополнительный поиск информации
        if (n <= 0) return 0L;
        long a = 0L; // F(k)
        long b = 1L % m; // F(k+1)
        for (int i = 63 - Long.numberOfLeadingZeros(n); i >= 0; i--) {
            long c = a * ((2L * b % m) - a + m) % m;        // F(2k)
            long d = (a * a % m + b * b % m) % m;           // F(2k+1)
            if (((n >>> i) & 1L) == 1L) {
                a = d;
                b = (c + d) % m;
            } else {
                a = c;
                b = d;
            }
        }
        return a;
    }


}

