package by.it.group451051.malezh.lesson07;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Scanner;

/*
Расстояние Левенштейна: рекурсивное ДП с мемоизацией.
*/

public class A_EditDist {

    int getDistanceEdinting(String one, String two) {
        int n = one.length();
        int m = two.length();
        int[][] memo = new int[n + 1][m + 1];
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }
        return editDist(one, two, n, m, memo);
    }

    private int editDist(String one, String two, int i, int j, int[][] memo) {
        if (i == 0) {
            return j;
        }
        if (j == 0) {
            return i;
        }
        if (memo[i][j] != -1) {
            return memo[i][j];
        }
        int cost = one.charAt(i - 1) == two.charAt(j - 1) ? 0 : 1;
        int deleteCost = editDist(one, two, i - 1, j, memo) + 1;
        int insertCost = editDist(one, two, i, j - 1, memo) + 1;
        int replaceCost = editDist(one, two, i - 1, j - 1, memo) + cost;
        memo[i][j] = Math.min(deleteCost, Math.min(insertCost, replaceCost));
        return memo[i][j];
    }

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = A_EditDist.class.getResourceAsStream("dataABC.txt");
        A_EditDist instance = new A_EditDist();
        Scanner scanner = new Scanner(stream);
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
    }
}
