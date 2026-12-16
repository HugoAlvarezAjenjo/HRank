package es.hugoalvarezajenjo.hrank.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class TooManySubscribersException extends RuntimeException {
    public TooManySubscribersException() {
        super("Too many scoreboard subscribers");
    }
}
