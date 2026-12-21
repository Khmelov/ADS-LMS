package by.it.group451051.malezh.lesson06;

import java.io.BufferedInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/*
Задача на программирование: наибольшая невозрастающая подпоследовательность.
1<=n<=1E5 -> требуется решение за O(n log n) с восстановлением индексов (с 1).
*/

public class C_LongNotUpSubSeq {

    private int[] lastIndices = new int[0];

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_LongNotUpSubSeq.class.getResourceAsStream("dataC.txt");
        C_LongNotUpSubSeq instance = new C_LongNotUpSubSeq();
        int result = instance.getNotUpSeqSize(stream);
        System.out.println(result);
        for (int idx : instance.getLastIndices()) {
            System.out.print(idx + " ");
        }
    }

    int[] getLastIndices() {
        return lastIndices;
    }

    int getNotUpSeqSize(InputStream stream) throws FileNotFoundException {
        BufferedInputStream in = new BufferedInputStream(stream);
        int n = nextInt(in);
        int[] m = new int[n];
        for (int i = 0; i < n; i++) {
            m[i] = nextInt(in);
        }
        if (n == 0) {
            lastIndices = new int[0];
            return 0;
        }

        // tailValues поддерживается в невозрастающем порядке
        int[] tailValues = new int[n];
        int[] tailPos = new int[n];
        int[] prev = new int[n];
        int length = 0;

        for (int i = 0; i < n; i++) {
            int value = m[i];
            int left = 0;
            int right = length;
            // ищем первую позицию, где tailValues[pos] < value
            while (left < right) {
                int mid = left + (right - left) / 2;
                if (tailValues[mid] >= value) {
                    left = mid + 1;
                } else {
                    right = mid;
                }
            }
            tailValues[left] = value;
            tailPos[left] = i;
            prev[i] = (left > 0) ? tailPos[left - 1] : -1;
            if (left == length) {
                length++;
            }
        }

        // восстановление индексов (1-индексация)
        int[] indices = new int[length];
        int curr = tailPos[length - 1];
        for (int k = length - 1; k >= 0; k--) {
            indices[k] = curr + 1;
            curr = prev[curr];
        }
        lastIndices = indices;

        return length;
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
}
