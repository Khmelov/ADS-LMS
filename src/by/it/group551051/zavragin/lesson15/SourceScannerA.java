package by.it.group551051.zavragin.lesson15;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    private record Source(String path, int size) {
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<Source> sources = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java") && Files.isRegularFile(p)).forEach(p -> {
                String text = read(p);
                if (text.contains("@Test") || text.contains("org.junit.Test")) return;
                int size = process(text).getBytes(StandardCharsets.UTF_8).length;
                sources.add(new Source(root.relativize(p).toString(), size));
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        sources.sort(Comparator.comparingInt(Source::size).thenComparing(Source::path));
        StringBuilder out = new StringBuilder();
        for (Source s : sources) out.append(s.size()).append(' ').append(s.path()).append('\n');
        System.out.print(out);
    }

    // некорректные байты пропускаются, MalformedInputException не возникает
    private static String read(Path path) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE)
                    .decode(ByteBuffer.wrap(Files.readAllBytes(path)))
                    .toString();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String process(String text) {
        StringBuilder result = new StringBuilder(text.length());
        text.lines().forEach(line -> {
            String s = line.stripLeading();
            if (!s.startsWith("package ") && !s.startsWith("import ")) result.append(line).append('\n');
        });
        int from = 0, to = result.length();
        while (from < to && result.charAt(from) < 33) from++;
        while (to > from && result.charAt(to - 1) < 33) to--;
        return result.substring(from, to);
    }
}
