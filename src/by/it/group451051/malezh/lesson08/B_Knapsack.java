package by.it.group451051.malezh.lesson08;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Задача на программирование: рюкзак без повторов (0/1).
*/

public class B_Knapsack {

    int getMaxWeight(InputStream stream) {
        Scanner scanner = new Scanner(stream);
        int w = scanner.nextInt();
        int n = scanner.nextInt();
        int[] gold = new int[n];
        for (int i = 0; i < n; i++) {
            gold[i] = scanner.nextInt();
        }

        // 1D DP: обход вместимости справа налево гарантирует однократное использование каждого слитка
        int[] dp = new int[w + 1];
        for (int weight : gold) {
            if (weight <= 0 || weight > w) {
                continue;
            }
            for (int cap = w; cap >= weight; cap--) {
                int candidate = dp[cap - weight] + weight;
                if (candidate > dp[cap]) {
                    dp[cap] = candidate;
                }
            }
        }
        return dp[w];
    }

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = B_Knapsack.class.getResourceAsStream("dataB.txt");
        B_Knapsack instance = new B_Knapsack();
        int res = instance.getMaxWeight(stream);
        System.out.println(res);
    }
}
