package by.it.a_khmelev.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    private static int[] parent;
    private static int[] rank;
    private static int[] size;
    private static int count;

    private static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    private static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) return;
        if (rank[ra] < rank[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
        if (rank[ra] == rank[rb]) rank[ra]++;
    }

    private static int add(String site, Map<String, Integer> ids) {
        Integer id = ids.get(site);
        if (id != null) return id;
        id = count++;
        if (id >= parent.length) {
            int[] newParent = new int[parent.length * 2];
            int[] newRank = new int[parent.length * 2];
            int[] newSize = new int[parent.length * 2];
            System.arraycopy(parent, 0, newParent, 0, parent.length);
            System.arraycopy(rank, 0, newRank, 0, rank.length);
            System.arraycopy(size, 0, newSize, 0, size.length);
            parent = newParent;
            rank = newRank;
            size = newSize;
        }
        parent[id] = id;
        rank[id] = 0;
        size[id] = 1;
        ids.put(site, id);
        return id;
    }

    public static void main(String[] args) {
        parent = new int[16];
        rank = new int[16];
        size = new int[16];
        count = 0;
        Map<String, Integer> ids = new HashMap<>();
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\+");
            if (parts.length != 2) continue;
            int first = add(parts[0].trim(), ids);
            int second = add(parts[1].trim(), ids);
            union(first, second);
        }

        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (find(i) == i) result.add(size[i]);
        }
        Collections.sort(result, Collections.reverseOrder());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < result.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(result.get(i));
        }
        System.out.println(sb);
    }
}
