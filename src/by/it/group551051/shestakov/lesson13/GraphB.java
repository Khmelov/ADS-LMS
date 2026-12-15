package by.it.a_khmelev.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;

public class GraphB {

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

        int visited = 0;
        while (!queue.isEmpty()) {
            String vertex = queue.poll();
            visited++;
            List<String> next = graph.get(vertex);
            if (next != null) {
                for (String to : next) {
                    int value = indegree.get(to) - 1;
                    indegree.put(to, value);
                    if (value == 0) queue.add(to);
                }
            }
        }

        System.out.println(visited == indegree.size() ? "no" : "yes");
    }
}
