package com.reborn.forbidden.client.search;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * Lazy hanzi->pinyin table powering the creative inventory search, so typing
 * latin pinyin ("ou", "ju", "xica"...) also matches Chinese item names
 * (欧氏菊, 细语草...). Vanilla's search only does a literal substring check on
 * the localized tooltip text, which cannot cross scripts.
 *
 * The table (44k entries, tone-stripped, 4 readings max per char) is built
 * from mozillazg/pinyin-data 0.16.0 (MIT) at build time and shipped gzipped
 * (about 180 KB). Loaded once on first use.
 */
public final class PinyinSearch {

    private static volatile Map<Integer, String[]> dict;

    private PinyinSearch() {
    }

    /**
     * @param haystack the (already lowercased) tooltip line vanilla is testing
     * @param query    the raw search box text
     * @return true when the line's pinyin reading contains the query
     */
    public static boolean matches(String haystack, String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty()) {
            return false;
        }
        boolean hasLatin = false;
        for (int i = 0; i < q.length(); i++) {
            char c = q.charAt(i);
            if (c >= 'a' && c <= 'z') {
                hasLatin = true;
                break;
            }
        }
        if (!hasLatin) {
            // Chinese query: the vanilla literal check already covers it.
            return false;
        }
        Map<Integer, String[]> table = dict();
        if (table.isEmpty()) {
            return false;
        }
        StringBuilder full = new StringBuilder(haystack.length());
        StringBuilder initials = new StringBuilder(haystack.length());
        for (int i = 0; i < haystack.length(); ) {
            int cp = haystack.codePointAt(i);
            i += Character.charCount(cp);
            String[] readings = table.get(cp);
            if (readings == null) {
                full.appendCodePoint(cp);
                initials.appendCodePoint(cp);
            } else {
                full.append(readings[0]);
                initials.append(readings[0].charAt(0));
            }
        }
        // Queries like "xi cao" are compared without the space as well, so
        // multi-word pinyin finds multi-char names.
        String qSpaced = q.replace(" ", "");
        return full.toString().contains(qSpaced)
                || initials.toString().contains(qSpaced);
    }

    private static Map<Integer, String[]> dict() {
        Map<Integer, String[]> local = dict;
        if (local == null) {
            synchronized (PinyinSearch.class) {
                local = dict;
                if (local == null) {
                    local = load();
                    dict = local;
                }
            }
        }
        return local;
    }

    private static Map<Integer, String[]> load() {
        Map<Integer, String[]> table = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new GZIPInputStream(
                        PinyinSearch.class.getResourceAsStream(
                                "/assets/forbiddenmagicreborn/pinyin/dict.txt.gz")),
                StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int space = line.indexOf(' ');
                if (space <= 0) {
                    continue;
                }
                int cp;
                try {
                    cp = Integer.parseInt(line.substring(0, space), 16);
                } catch (NumberFormatException e) {
                    continue;
                }
                table.put(cp, line.substring(space + 1).split(" "));
            }
        } catch (Exception e) {
            // Missing/corrupt table: pinyin search silently degrades to off.
        }
        return table;
    }
}
