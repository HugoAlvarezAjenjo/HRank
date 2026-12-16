package es.hugoalvarezajenjo.hrank.service;

import java.text.Normalizer;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class Slugs {
    public static final int MAX_LENGTH = 60;
    private static final Pattern VALID = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");
    private static final String FALLBACK = "hackathon";

    private Slugs() {
    }

    public static String fromTitle(String title) {
        String ascii = DIACRITICS.matcher(Normalizer.normalize(title, Normalizer.Form.NFD)).replaceAll("");
        String slug = NON_ALPHANUMERIC.matcher(ascii.toLowerCase(Locale.ROOT)).replaceAll("-");
        slug = trimDashes(slug.length() > MAX_LENGTH ? slug.substring(0, MAX_LENGTH) : slug);
        return slug.isEmpty() ? FALLBACK : slug;
    }

    public static String unique(String base, Predicate<String> taken) {
        String candidate = base;
        for (int suffix = 2; taken.test(candidate); suffix++) {
            String tail = "-" + suffix;
            String head = base.length() + tail.length() > MAX_LENGTH ? base.substring(0, MAX_LENGTH - tail.length()) : base;
            candidate = trimDashes(head) + tail;
        }
        return candidate;
    }

    public static boolean isValid(String slug) {
        return slug != null && slug.length() >= 3 && slug.length() <= MAX_LENGTH && VALID.matcher(slug).matches();
    }

    private static String trimDashes(String value) {
        int start = 0;
        int end = value.length();
        while (start < end && value.charAt(start) == '-') {
            start++;
        }
        while (end > start && value.charAt(end - 1) == '-') {
            end--;
        }
        return value.substring(start, end);
    }
}
