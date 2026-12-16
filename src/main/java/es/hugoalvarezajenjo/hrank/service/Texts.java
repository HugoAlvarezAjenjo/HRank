package es.hugoalvarezajenjo.hrank.service;

public final class Texts {
    private Texts() {
    }

    /** Returns the stripped value, or throws messageKey (with maxLength as its argument) if it is blank or too long. */
    public static String required(String value, int maxLength, String messageKey) {
        String stripped = value == null ? "" : value.strip();
        if (stripped.isEmpty() || stripped.length() > maxLength) {
            throw new InvalidInputException(messageKey, maxLength);
        }
        return stripped;
    }
}
