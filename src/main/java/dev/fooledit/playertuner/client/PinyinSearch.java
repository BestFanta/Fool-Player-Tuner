package dev.fooledit.playertuner.client;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PinyinSearch {
    private static final int MAX_VARIANTS = 96;
    private static final Map<Integer, String[]> READINGS = loadReadings();
    private static final Map<String, PinyinForms> CACHE = new ConcurrentHashMap<>();

    private PinyinSearch() {
    }

    public static boolean matches(String text, String rawQuery) {
        String query = normalize(rawQuery);
        if (query.isEmpty()) {
            return false;
        }
        PinyinForms forms = CACHE.computeIfAbsent(text == null ? "" : text, PinyinSearch::buildForms);
        for (String value : forms.full()) {
            if (value.contains(query)) {
                return true;
            }
        }
        for (String value : forms.initials()) {
            if (value.contains(query)) {
                return true;
            }
        }
        return false;
    }

    private static PinyinForms buildForms(String text) {
        return new PinyinForms(buildVariants(text, false), buildVariants(text, true));
    }

    private static List<String> buildVariants(String text, boolean initials) {
        List<String> variants = new ArrayList<>();
        variants.add("");
        text.codePoints().forEach(codePoint -> {
            String[] readings = READINGS.get(codePoint);
            String[] options;
            if (readings != null && readings.length > 0) {
                options = initials ? initialOptions(readings) : readings;
            } else if (Character.isLetterOrDigit(codePoint)) {
                options = new String[]{new String(Character.toChars(codePoint)).toLowerCase(Locale.ROOT)};
            } else {
                return;
            }

            Map<String, Boolean> next = new LinkedHashMap<>();
            for (String prefix : variants) {
                for (String option : options) {
                    if (option.isEmpty()) {
                        continue;
                    }
                    next.put(prefix + option, Boolean.TRUE);
                    if (next.size() >= MAX_VARIANTS) {
                        break;
                    }
                }
                if (next.size() >= MAX_VARIANTS) {
                    break;
                }
            }
            variants.clear();
            variants.addAll(next.keySet());
        });
        return List.copyOf(variants);
    }

    private static String[] initialOptions(String[] readings) {
        Map<String, Boolean> initials = new LinkedHashMap<>();
        for (String reading : readings) {
            if (!reading.isEmpty()) {
                initials.put(reading.substring(0, 1), Boolean.TRUE);
                if (reading.startsWith("zh") || reading.startsWith("ch") || reading.startsWith("sh")) {
                    initials.put(reading.substring(0, 2), Boolean.TRUE);
                }
            }
        }
        return initials.keySet().toArray(String[]::new);
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder normalized = new StringBuilder(value.length());
        value.codePoints().forEach(codePoint -> {
            if (Character.isLetterOrDigit(codePoint)) {
                normalized.appendCodePoint(Character.toLowerCase(codePoint));
            }
        });
        return normalized.toString().toLowerCase(Locale.ROOT);
    }

    private static Map<Integer, String[]> loadReadings() {
        Map<Integer, String[]> readings = new HashMap<>();
        try (InputStream stream = PinyinSearch.class.getResourceAsStream("/assets/playertuner/pinyin.tsv")) {
            if (stream == null) {
                return Map.of();
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    int separator = line.indexOf('\t');
                    if (separator <= 0 || separator + 1 >= line.length()) {
                        continue;
                    }
                    try {
                        int codePoint = Integer.parseInt(line.substring(0, separator), 16);
                        readings.put(codePoint, line.substring(separator + 1).split(","));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return Map.copyOf(readings);
    }

    private record PinyinForms(List<String> full, List<String> initials) {
    }
}