package by.it.group551051.zavragin.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.TreeMap;

public class GraphA {

    public static void main(String[] args) {
        Map<String, List<String>> graph = read();
        Map<String, Integer> incoming = new HashMap<>();
        for (List<String> targets : graph.values())
            for (String to : targets) incoming.merge(to, 1, Integer::sum);

        // алгоритм Кана; PriorityQueue даёт лексикографический порядок при равнозначности
        PriorityQueue<String> ready = new PriorityQueue<>();
        for (String v : graph.keySet())
            if (!incoming.containsKey(v)) ready.add(v);

        List<String> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            String v = ready.poll();
            order.add(v);
            for (String to : graph.get(v))
                if (incoming.merge(to, -1, Integer::sum) == 0) ready.add(to);
        }
        System.out.println(String.join(" ", order));
    }

    // Читает "a -> b, c -> d" в список смежности; вершины упорядочены лексикографически
    private static Map<String, List<String>> read() {
        String line = new Scanner(System.in).nextLine();
        Map<String, List<String>> graph = new TreeMap<>();
        for (String edge : line.split(",")) {
            String[] v = edge.split("->");
            String from = v[0].trim();
            String to = v[1].trim();
            graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            graph.computeIfAbsent(to, k -> new ArrayList<>());
        }
        return graph;
    }
}
