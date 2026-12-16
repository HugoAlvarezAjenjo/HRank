package es.hugoalvarezajenjo.hrank.service;

import lombok.Getter;

/** A user error, carrying a message key so the web layer can show it in the user's language. */
@Getter
public class InvalidInputException extends RuntimeException {
    private final String messageKey;
    private final transient Object[] args;

    public InvalidInputException(String messageKey, Object... args) {
        super(messageKey);
        this.messageKey = messageKey;
        this.args = args;
    }
}
