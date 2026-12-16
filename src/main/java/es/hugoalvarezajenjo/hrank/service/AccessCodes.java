package es.hugoalvarezajenjo.hrank.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.regex.Pattern;

/** Team access codes: 16 characters from an alphabet without look-alikes (0/O, 1/I/L, U/V). */
@Component
public class AccessCodes {
    static final String ALPHABET = "ABCDEFGHJKMNPQRSTWXYZ23456789";
    static final int LENGTH = 16;
    private static final int GROUP = 4;
    private static final Pattern SEPARATORS = Pattern.compile("[\\s-]");

    private final SecureRandom random = new SecureRandom();

    public String generate() {
        StringBuilder code = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }

    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        return SEPARATORS.matcher(input).replaceAll("").toUpperCase(Locale.ROOT);
    }

    public static boolean isWellFormed(String normalized) {
        if (normalized.length() != LENGTH) {
            return false;
        }
        return normalized.chars().allMatch(c -> ALPHABET.indexOf(c) >= 0);
    }

    public static String format(String code) {
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < code.length(); i++) {
            if (i > 0 && i % GROUP == 0) {
                formatted.append('-');
            }
            formatted.append(code.charAt(i));
        }
        return formatted.toString();
    }
}
