package by.it.group551051.zavragin.lesson15;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

// Общий код для SourceScannerB и SourceScannerC
final class SourceCleaner {

    private SourceCleaner() {
    }

    static Path root() {
        return Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
    }

    static List<Path> javaFiles(Path root) {
        try (Stream<Path> walk = Files.walk(root)) {
            return walk.filter(p -> p.toString().endsWith(".java") && Files.isRegularFile(p)).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // сначала UTF-8, при MalformedInputException читаем как windows-1251
    static String read(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            try {
                return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
            } catch (CharacterCodingException e) {
                return new String(bytes, Charset.forName("windows-1251"));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static boolean isTest(String text) {
        return text.contains("@Test") || text.contains("org.junit.Test");
    }

    // Один проход: комментарии заменяются пробелом, строковые и символьные литералы не трогаются
    static String removeComments(String s) {
        int n = s.length();
        StringBuilder out = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (s.startsWith("//", i)) {
                while (i < n && s.charAt(i) != '\n' && s.charAt(i) != '\r') i++;
            } else if (s.startsWith("/*", i)) {
                i += 2;
                while (i < n && !s.startsWith("*/", i)) i++;
                i = Math.min(n, i + 2);
                out.append(' ');
            } else if (c == '"' || c == '\'') {
                String quote = s.startsWith("\"\"\"", i) ? "\"\"\"" : String.valueOf(c);
                int start = i;
                i += quote.length();
                while (i < n && !s.startsWith(quote, i)) i += s.charAt(i) == '\\' ? 2 : 1;
                i = Math.min(n, i + quote.length());
                out.append(s, start, i);
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    // убирает package и import, а также пустые строки
    static String removeHeader(String text) {
        StringBuilder out = new StringBuilder(text.length());
        text.lines().forEach(line -> {
            String s = line.stripLeading();
            while (s.startsWith("package ") || s.startsWith("import ")) {
                int end = s.indexOf(';');
                line = end < 0 ? "" : s.substring(end + 1);
                s = line.stripLeading();
            }
            if (!line.isBlank()) out.append(line).append('\n');
        });
        return out.toString();
    }

    // удаляет символы с кодом < 33 в начале и в конце
    static String trim(CharSequence s) {
        int from = 0, to = s.length();
        while (from < to && s.charAt(from) < 33) from++;
        while (to > from && s.charAt(to - 1) < 33) to--;
        return s.subSequence(from, to).toString();
    }
}
