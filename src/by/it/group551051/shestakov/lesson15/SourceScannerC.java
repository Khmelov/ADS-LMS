package by.it.a_khmelev.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerC {

    private static class Source {
        final String path;
        final String text;

        Source(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    private static final int LIMIT = 10;

    public static void main(String[] args) {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Path.of(src);
        List<Source> sources = new ArrayList<>();
        try (var walk = Files.walk(root)) {
            walk.filter(path -> path.toString().endsWith(".java")).forEach(path -> {
                try {
                    byte[] bytes = Files.readAllBytes(path);
                    String text = new String(bytes, StandardCharsets.UTF_8);
                    if (text.contains("@Test") || text.contains("org.junit.Test")) return;
                    String withoutComments = removeComments(text);
                    StringBuilder sb = new StringBuilder();
                    String[] lines = withoutComments.split("\n", -1);
                    for (String line : lines) {
                        String trimmed = line.trim();
                        if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) continue;
                        sb.append(line).append('\n');
                    }
                    String normalized = normalize(sb.toString());
                    sources.add(new Source(root.relativize(path).toString(), normalized));
                } catch (IOException ignored) {
                    // MalformedInputException and other read errors are intentionally ignored
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        sources.sort(Comparator.comparing(source -> source.path));
        for (int i = 0; i < sources.size(); i++) {
            Source source = sources.get(i);
            System.out.println(source.path);
            for (int j = 0; j < sources.size(); j++) {
                if (i == j) continue;
                Source other = sources.get(j);
                if (distance(source.text, other.text, LIMIT) < LIMIT) {
                    System.out.println(other.path);
                }
            }
        }
    }

    private static String normalize(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean space = true;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!space) {
                    sb.append(' ');
                    space = true;
                }
            } else {
                sb.append(c);
                space = false;
            }
        }
        return sb.toString().trim();
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int state = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            char next = i + 1 < text.length() ? text.charAt(i + 1) : '\0';
            switch (state) {
                case 0:
                    if (c == '/' && next == '/') {
                        state = 3;
                        i++;
                    } else if (c == '/' && next == '*') {
                        state = 4;
                        i++;
                        sb.append(' ');
                    } else {
                        sb.append(c);
                        if (c == '"') state = 1;
                        else if (c == '\'') state = 2;
                    }
                    break;
                case 1:
                    sb.append(c);
                    if (c == '\\' && i + 1 < text.length()) sb.append(text.charAt(++i));
                    else if (c == '"') state = 0;
                    break;
                case 2:
                    sb.append(c);
                    if (c == '\\' && i + 1 < text.length()) sb.append(text.charAt(++i));
                    else if (c == '\'') state = 0;
                    break;
                case 3:
                    if (c == '\n') {
                        sb.append(c);
                        state = 0;
                    }
                    break;
                case 4:
                    if (c == '*' && next == '/') {
                        state = 0;
                        i++;
                    } else if (c == '\n') {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.toString();
    }

    private static int distance(String a, String b, int limit) {
        int n = a.length();
        int m = b.length();
        if (Math.abs(n - m) >= limit) return limit;
        if (a.equals(b)) return 0;
        int inf = limit;
        int[] prev = new int[m + 1];
        int[] cur = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j < limit ? j : inf;
        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - limit + 1);
            int to = Math.min(m, i + limit - 1);
            if (from > to) {
                int[] tmp = prev;
                prev = cur;
                cur = tmp;
                continue;
            }
            cur[0] = i < limit ? i : inf;
            for (int j = from; j <= to; j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                int best = prev[j - 1] + cost;
                int deletion = prev[j] + 1;
                int insertion = cur[j - 1] + 1;
                if (deletion < best) best = deletion;
                if (insertion < best) best = insertion;
                cur[j] = best > inf ? inf : best;
            }
            if (from > 1) cur[from - 1] = inf;
            if (to < m) cur[to + 1] = inf;
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        int result = m <= n + limit - 1 && m >= n - limit + 1 ? prev[m] : inf;
        return result < limit ? result : limit;
    }
}
