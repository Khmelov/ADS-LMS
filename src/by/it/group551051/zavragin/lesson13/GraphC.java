package by.it.group551051.zavragin.lesson13;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;

public class GraphC {

    public static void main(String[] args) {
        Map<String, List<String>> graph = read();

        // Косарайю, шаг 1: порядок выхода из вершин
        List<String> finished = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        for (String v : graph.keySet()) dfs(v, graph, visited, finished);

        // шаг 2: обход обращённого графа даёт компоненты
        Map<String, List<String>> reversed = new HashMap<>();
        for (String v : graph.keySet()) reversed.put(v, new ArrayList<>());
        for (Map.Entry<String, List<String>> e : graph.entrySet())
            for (String to : e.getValue()) reversed.get(to).add(e.getKey());

        visited.clear();
        List<String> names = new ArrayList<>();
        Map<String, Integer> componentOf = new HashMap<>();
        for (int i = finished.size() - 1; i >= 0; i--) {
            List<String> component = new ArrayList<>();
            dfs(finished.get(i), reversed, visited, component);
            if (component.isEmpty()) continue;
            Collections.sort(component);
            for (String v : component) componentOf.put(v, names.size());
            names.add(String.join("", component));
        }

        // топологическая сортировка конденсации: от истоков к стокам
        int[] incoming = new int[names.size()];
        List<List<Integer>> links = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) links.add(new ArrayList<>());
        for (Map.Entry<String, List<String>> e : graph.entrySet())
            for (String to : e.getValue()) {
                int a = componentOf.get(e.getKey());
                int b = componentOf.get(to);
                if (a != b) {
                    links.get(a).add(b);
                    incoming[b]++;
                }
            }

        PriorityQueue<Integer> ready = new PriorityQueue<>(Comparator.comparing((Integer i) -> names.get(i)));
        for (int i = 0; i < names.size(); i++)
            if (incoming[i] == 0) ready.add(i);
        while (!ready.isEmpty()) {
            int c = ready.poll();
            System.out.print(names.get(c) + "\n");
            for (int next : links.get(c))
                if (--incoming[next] == 0) ready.add(next);
        }
    }

    private static void dfs(String v, Map<String, List<String>> graph, Set<String> visited, List<String> out) {
        if (!visited.add(v)) return;
        for (String to : graph.get(v)) dfs(to, graph, visited, out);
        out.add(v);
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
