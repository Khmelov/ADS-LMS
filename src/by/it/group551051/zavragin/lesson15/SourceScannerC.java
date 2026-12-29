package by.it.group551051.zavragin.lesson15;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

public class SourceScannerC {

    private static final int LIMIT = 10; // копия, если правок меньше

    private record Source(String path, String text, int[] frequency) {
    }

    public static void main(String[] args) {
        Path root = SourceCleaner.root();
        List<Source> sources = new ArrayList<>(SourceCleaner.javaFiles(root).parallelStream()
                .map(p -> load(root, p))
                .filter(Objects::nonNull)
                .toList());
        // по длине: тексты с разницей длин >= LIMIT копиями быть не могут
        sources.sort(Comparator.comparingInt(s -> s.text().length()));

        int n = sources.size();
        List<List<String>> copies = new ArrayList<>();
        for (int i = 0; i < n; i++) copies.add(Collections.synchronizedList(new ArrayList<>()));

        IntStream.range(0, n).parallel().forEach(i -> {
            Source a = sources.get(i);
            for (int j = i + 1; j < n; j++) {
                Source b = sources.get(j);
                if (b.text().length() - a.text().length() >= LIMIT) break;
                if (isCopy(a, b)) {
                    copies.get(i).add(b.path());
                    copies.get(j).add(a.path());
                }
            }
        });

        StringBuilder out = new StringBuilder();
        IntStream.range(0, n).boxed()
                .filter(i -> !copies.get(i).isEmpty())
                .sorted(Comparator.comparing((Integer i) -> sources.get(i).path()))
                .forEach(i -> {
                    out.append(sources.get(i).path()).append('\n');
                    copies.get(i).stream().sorted().forEach(c -> out.append(c).append('\n'));
                });
        System.out.print(out);
    }

    private static Source load(Path root, Path path) {
        String text = SourceCleaner.read(path);
        if (SourceCleaner.isTest(text)) return null;
        text = SourceCleaner.removeHeader(SourceCleaner.removeComments(text));
        StringBuilder line = new StringBuilder(text.length());
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                space = true;
            } else {
                if (space && !line.isEmpty()) line.append(' ');
                space = false;
                line.append(c);
            }
        }
        int[] frequency = new int[128];
        for (int i = 0; i < line.length(); i++) frequency[line.charAt(i) & 127]++;
        return new Source(root.relativize(path).toString(), line.toString(), frequency);
    }

    private static boolean isCopy(Source a, Source b) {
        // быстрый отсев: одна правка меняет суммарную разницу частот не более чем на 2
        int difference = 0;
        for (int i = 0; i < 128; i++) difference += Math.abs(a.frequency()[i] - b.frequency()[i]);
        if (difference > 2 * (LIMIT - 1)) return false;
        return distance(a.text(), b.text(), LIMIT - 1) < LIMIT;
    }

    // Левенштейн только в полосе шириной 2k+1: O(k*n). Если расстояние больше k, вернёт k+1
    static int distance(String a, String b, int k) {
        if (Math.abs(a.length() - b.length()) > k) return k + 1;
        int from = 0, endA = a.length(), endB = b.length();
        while (from < endA && from < endB && a.charAt(from) == b.charAt(from)) from++;
        while (endA > from && endB > from && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }
        int n = endA - from, m = endB - from;
        int[] previous = new int[m + 1];
        int[] current = new int[m + 1];
        Arrays.fill(previous, k + 1);
        Arrays.fill(current, k + 1);
        for (int j = 0; j <= Math.min(m, k); j++) previous[j] = j;
        for (int i = 1; i <= n; i++) {
            int low = Math.max(1, i - k), high = Math.min(m, i + k);
            current[low - 1] = low == 1 && i <= k ? i : k + 1;
            int best = current[low - 1];
            for (int j = low; j <= high; j++) {
                int cost = a.charAt(from + i - 1) == b.charAt(from + j - 1) ? 0 : 1;
                int value = Math.min(previous[j - 1] + cost, Math.min(previous[j], current[j - 1]) + 1);
                current[j] = Math.min(value, k + 1);
                best = Math.min(best, current[j]);
            }
            if (best > k) return k + 1;
            int[] t = previous;
            previous = current;
            current = t;
        }
        return previous[m];
    }
}
