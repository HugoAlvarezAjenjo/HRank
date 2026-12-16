package es.hugoalvarezajenjo.hrank.security;

import java.io.Serializable;

/** A team session. It keeps the code it was opened with, so regenerating the code ends the session. */
public record TeamPrincipal(Long teamId, String accessCode) implements Serializable {
}
