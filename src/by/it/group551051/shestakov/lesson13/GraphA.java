package by.it.a_khmelev.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String line = scanner.nextLine();

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> indegree = new HashMap<>();
        if (!line.isBlank()) {
            for (String part : line.split(",")) {
                String[] ends = part.split("->");
                if (ends.length != 2) continue;
                String from = ends[0].trim();
                String to = ends[1].trim();
                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                indegree.putIfAbsent(from, 0);
                indegree.put(to, indegree.getOrDefault(to, 0) + 1);
            }
        }

        PriorityQueue<String> queue = new PriorityQueue<>();
        for (Map.Entry<String, Integer> entry : indegree.entrySet()) {
            if (entry.getValue() == 0) queue.add(entry.getKey());
        }

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String vertex = queue.poll();
            result.add(vertex);
            List<String> next = graph.get(vertex);
            if (next != null) {
                for (String to : next) {
                    int value = indegree.get(to) - 1;
                    indegree.put(to, value);
                    if (value == 0) queue.add(to);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < result.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(result.get(i));
        }
        System.out.println(sb);
    }
}
