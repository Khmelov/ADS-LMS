package by.it.group551051.zavragin.lesson15;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerB {

    private record Source(String path, int size) {
    }

    public static void main(String[] args) {
        Path root = SourceCleaner.root();
        List<Source> sources = new ArrayList<>();
        for (Path p : SourceCleaner.javaFiles(root)) {
            String text = SourceCleaner.read(p);
            if (SourceCleaner.isTest(text)) continue;
            text = SourceCleaner.trim(SourceCleaner.removeHeader(SourceCleaner.removeComments(text)));
            sources.add(new Source(root.relativize(p).toString(), text.getBytes(StandardCharsets.UTF_8).length));
        }
        sources.sort(Comparator.comparingInt(Source::size).thenComparing(Source::path));
        StringBuilder out = new StringBuilder();
        for (Source s : sources) out.append(s.size()).append(' ').append(s.path()).append('\n');
        System.out.print(out);
    }
}
