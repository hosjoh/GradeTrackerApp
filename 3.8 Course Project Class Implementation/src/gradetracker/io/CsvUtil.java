package gradetracker.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Minimal CSV utility with quoting support (no external libraries). */
public final class CsvUtil {
    private CsvUtil() {}

    public static List<String[]> readAll(Path file) throws IOException {
        ensureFile(file);
        List<String[]> rows = new ArrayList<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank()) continue;
            rows.add(parse(line));
        }
        return rows;
    }

    public static void writeAll(Path file, List<String[]> rows) throws IOException {
        ensureFile(file);
        List<String> lines = new ArrayList<>(rows.size());
        for (String[] r : rows) lines.add(join(r));
        Files.write(file, lines, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private static void ensureFile(Path file) throws IOException {
        if (!Files.exists(file.getParent())) Files.createDirectories(file.getParent());
        if (!Files.exists(file)) Files.createFile(file);
    }

    private static String[] parse(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { 
                        cur.append('"'); i++;
                    } else {
                        inQuotes = false;
                    }
                } else cur.append(ch);
            } else {
                if (ch == ',') { out.add(cur.toString()); cur.setLength(0); }
                else if (ch == '"') inQuotes = true;
                else cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out.toArray(String[]::new);
    }

    private static String join(String[] fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(',');
            String f = fields[i] == null ? "" : fields[i];
            boolean needsQuote = f.contains(",") || f.contains("\"") || f.contains("\n") || f.contains("\r");
            if (needsQuote) {
                sb.append('"').append(f.replace("\"", "\"\"")).append('"');
            } else sb.append(f);
        }
        return sb.toString();
    }
}
