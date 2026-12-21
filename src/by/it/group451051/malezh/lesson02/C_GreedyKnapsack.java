package by.it.group451051.malezh.lesson02;

/*
Даны
1) объем рюкзака 60
2) число возможных предметов 4
3) сам набор предметов
    60 20
    100 50
    120 30
    100 50
Все это указано в файле greedyKnapsack.txt

Необходимо собрать наиболее дорогой вариант рюкзака для этого объема
Предметы можно резать на кусочки (т.е. алгоритм будет жадным)
 */

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

public class C_GreedyKnapsack {
    public static void main(String[] args) throws FileNotFoundException {
        long startTime = System.currentTimeMillis();
        InputStream inputStream = C_GreedyKnapsack.class.getResourceAsStream("greedyKnapsack.txt");
        double costFinal = new C_GreedyKnapsack().calc(inputStream);
        long finishTime = System.currentTimeMillis();
        System.out.printf("Общая стоимость %f (время %d)", costFinal, finishTime - startTime);
    }

    double calc(InputStream inputStream) throws FileNotFoundException {
        Scanner input = new Scanner(inputStream);
        int n = input.nextInt();
        int W = input.nextInt();
        Item[] items = new Item[n];
        for (int i = 0; i < n; i++) {
            items[i] = new Item(input.nextInt(), input.nextInt());
        }
        for (Item item : items) {
            System.out.println(item);
        }
        System.out.printf("Всего предметов: %d. Рюкзак вмещает %d кг.\n", n, W);

        //сортируем предметы собственной сортировкой слиянием по убыванию удельной стоимости
        if (items.length > 1) {
            Item[] buffer = new Item[items.length];
            mergeSort(items, buffer, 0, items.length - 1);
        }

        double result = 0;
        int remaining = W;
        for (Item item : items) {
            if (remaining <= 0) {
                break;
            }
            if (item.weight == 0) {
                if (item.cost > 0) {
                    result += item.cost;
                }
                continue;
            }
            if (item.weight <= remaining) {
                result += item.cost;
                remaining -= item.weight;
            } else {
                result += ((double) item.cost / item.weight) * remaining;
                remaining = 0;
            }
        }

        System.out.printf("Удалось собрать рюкзак на сумму %f\n", result);
        return result;
    }

    private void mergeSort(Item[] items, Item[] buffer, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(items, buffer, left, mid);
        mergeSort(items, buffer, mid + 1, right);
        int i = left;
        int j = mid + 1;
        int k = left;
        while (i <= mid && j <= right) {
            if (items[i].compareTo(items[j]) <= 0) {
                buffer[k++] = items[i++];
            } else {
                buffer[k++] = items[j++];
            }
        }
        while (i <= mid) {
            buffer[k++] = items[i++];
        }
        while (j <= right) {
            buffer[k++] = items[j++];
        }
        System.arraycopy(buffer, left, items, left, right - left + 1);
    }

    private static class Item implements Comparable<Item> {
        int cost;
        int weight;

        Item(int cost, int weight) {
            this.cost = cost;
            this.weight = weight;
        }

        @Override
        public String toString() {
            return "Item{" +
                    "cost=" + cost +
                    ", weight=" + weight +
                    '}';
        }

        @Override
        public int compareTo(Item o) {
            if (this.weight == 0 && o.weight == 0) {
                return Integer.compare(o.cost, this.cost);
            }
            if (this.weight == 0) {
                return this.cost > 0 ? -1 : 1;
            }
            if (o.weight == 0) {
                return o.cost > 0 ? 1 : -1;
            }
            return Long.compare((long) o.cost * this.weight, (long) this.cost * o.weight);
        }
    }
}
