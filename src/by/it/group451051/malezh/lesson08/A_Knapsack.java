package by.it.group451051.malezh.lesson08;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Задача на программирование: рюкзак с повторами.
*/

public class A_Knapsack {

    int getMaxWeight(InputStream stream) {
        Scanner scanner = new Scanner(stream);
        int w = scanner.nextInt();
        int n = scanner.nextInt();
        int[] gold = new int[n];
        for (int i = 0; i < n; i++) {
            gold[i] = scanner.nextInt();
        }

        int[] dp = new int[w + 1];
        for (int cap = 1; cap <= w; cap++) {
            int best = dp[cap];
            for (int weight : gold) {
                if (weight > 0 && weight <= cap) {
                    int candidate = dp[cap - weight] + weight;
                    if (candidate > best) {
                        best = candidate;
                    }
                }
            }
            dp[cap] = best;
        }
        return dp[w];
    }

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = A_Knapsack.class.getResourceAsStream("dataA.txt");
        A_Knapsack instance = new A_Knapsack();
        int res = instance.getMaxWeight(stream);
        System.out.println(res);
    }
}
