package by.it.a_khmelev.lesson13;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class GraphC {

    private static final Map<String, List<String>> graph = new HashMap<>();
    private static final Map<String, List<String>> reverse = new HashMap<>();
    private static final Set<String> visited = new HashSet<>();
    private static final List<String> order = new ArrayList<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String line = scanner.nextLine();

        Set<String> vertices = new HashSet<>();
        if (!line.isBlank()) {
            for (String part : line.split(",")) {
                String[] ends = part.split("->");
                if (ends.length != 2) continue;
                String from = ends[0].trim();
                String to = ends[1].trim();
                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                reverse.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
                vertices.add(from);
                vertices.add(to);
            }
        }

        List<String> sortedVertices = new ArrayList<>(vertices);
        Collections.sort(sortedVertices);
        for (String vertex : sortedVertices) {
            if (!visited.contains(vertex)) dfs(vertex);
        }

        visited.clear();
        for (int i = order.size() - 1; i >= 0; i--) {
            String start = order.get(i);
            if (visited.contains(start)) continue;
            List<String> component = new ArrayList<>();
            dfsReverse(start, component);
            Collections.sort(component);
            StringBuilder sb = new StringBuilder();
            for (String vertex : component) sb.append(vertex);
            System.out.println(sb);
        }
    }

    private static void dfs(String vertex) {
        visited.add(vertex);
        List<String> next = graph.get(vertex);
        if (next != null) {
            List<String> sorted = new ArrayList<>(next);
            Collections.sort(sorted);
            for (String to : sorted) {
                if (!visited.contains(to)) dfs(to);
            }
        }
        order.add(vertex);
    }

    private static void dfsReverse(String vertex, List<String> component) {
        visited.add(vertex);
        component.add(vertex);
        List<String> next = reverse.get(vertex);
        if (next != null) {
            for (String to : next) {
                if (!visited.contains(to)) dfsReverse(to, component);
            }
        }
    }
}
