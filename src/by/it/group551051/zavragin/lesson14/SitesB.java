package by.it.group551051.zavragin.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    private static final Map<String, String> parent = new HashMap<>();
    private static final Map<String, Integer> size = new HashMap<>();

    public static void main(String[] args) {
        parent.clear();
        size.clear();
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNext()) {
            String line = scanner.next();
            if (line.equals("end")) break;
            String[] pair = line.split("\\+");
            add(pair[0]);
            add(pair[1]);
            union(pair[0], pair[1]);
        }
        List<Integer> result = new ArrayList<>();
        for (String site : parent.keySet())
            if (find(site).equals(site)) result.add(size.get(site));
        result.sort(Collections.reverseOrder());
        StringBuilder out = new StringBuilder();
        for (int s : result) out.append(s).append(' ');
        System.out.println(out.toString().trim());
    }

    private static void add(String site) {
        parent.putIfAbsent(site, site);
        size.putIfAbsent(site, 1);
    }

    // сокращение пути
    private static String find(String x) {
        String p = parent.get(x);
        if (p.equals(x)) return x;
        String root = find(p);
        parent.put(x, root);
        return root;
    }

    // объединение по размеру
    private static void union(String a, String b) {
        a = find(a);
        b = find(b);
        if (a.equals(b)) return;
        if (size.get(a) < size.get(b)) {
            String t = a;
            a = b;
            b = t;
        }
        parent.put(b, a);
        size.put(a, size.get(a) + size.get(b));
    }
}
