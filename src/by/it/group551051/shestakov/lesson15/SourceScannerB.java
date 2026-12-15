package by.it.a_khmelev.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerB {

    private static class Source {
        final int size;
        final String path;

        Source(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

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
                        if (trimmed.isEmpty()) continue;
                        sb.append(line).append('\n');
                    }
                    String result = trimLowChars(sb.toString());
                    int size = result.getBytes(StandardCharsets.UTF_8).length;
                    sources.add(new Source(size, root.relativize(path).toString()));
                } catch (IOException ignored) {
                    // MalformedInputException and other read errors are intentionally ignored
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        sources.sort(Comparator.comparingInt((Source s) -> s.size).thenComparing(s -> s.path));
        for (Source source : sources) {
            System.out.println(source.size + " " + source.path);
        }
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int state = 0; // 0 - normal, 1 - string, 2 - char, 3 - line comment, 4 - block comment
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
                    if (c == '\\' && i + 1 < text.length()) {
                        sb.append(text.charAt(++i));
                    } else if (c == '"') {
                        state = 0;
                    }
                    break;
                case 2:
                    sb.append(c);
                    if (c == '\\' && i + 1 < text.length()) {
                        sb.append(text.charAt(++i));
                    } else if (c == '\'') {
                        state = 0;
                    }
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

    private static String trimLowChars(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) < 33) start++;
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }
}
