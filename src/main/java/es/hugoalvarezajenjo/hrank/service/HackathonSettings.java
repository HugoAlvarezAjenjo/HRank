package es.hugoalvarezajenjo.hrank.service;

import java.time.LocalDateTime;

public record HackathonSettings(String title, String slug, LocalDateTime endTime, String timeZone, String phases) {
}
