package es.hugoalvarezajenjo.hrank.security;

/** The team was deleted or its code regenerated after this session was opened. */
public class TeamSessionExpiredException extends RuntimeException {
    public TeamSessionExpiredException() {
        super("Team session expired");
    }
}
