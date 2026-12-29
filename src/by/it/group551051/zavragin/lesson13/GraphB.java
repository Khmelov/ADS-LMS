package by.it.group551051.zavragin.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

public class GraphB {

    public static void main(String[] args) {
        Map<String, List<String>> graph = read();
        Map<String, Integer> state = new HashMap<>(); // 1 - в обходе, 2 - обработана
        boolean cycle = false;
        for (String v : graph.keySet())
            if (!state.containsKey(v) && hasCycle(v, graph, state)) {
                cycle = true;
                break;
            }
        System.out.println(cycle ? "yes" : "no");
    }

    private static boolean hasCycle(String v, Map<String, List<String>> graph, Map<String, Integer> state) {
        state.put(v, 1);
        for (String to : graph.get(v)) {
            Integer s = state.get(to);
            if (s == null && hasCycle(to, graph, state)) return true;
            if (s != null && s == 1) return true;
        }
        state.put(v, 2);
        return false;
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
