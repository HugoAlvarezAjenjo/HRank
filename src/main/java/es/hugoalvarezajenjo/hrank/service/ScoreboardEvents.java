package es.hugoalvarezajenjo.hrank.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/** Pushes a "changed" signal to open scoreboards over Server-Sent Events; they refetch the snapshot. */
@Slf4j
@Service
public class ScoreboardEvents {
    static final int MAX_SUBSCRIBERS = 500;

    private final Map<Long, List<SseEmitter>> subscribers = new ConcurrentHashMap<>();
    private final AtomicInteger total = new AtomicInteger();

    public SseEmitter subscribe(Long hackathonId) {
        if (total.incrementAndGet() > MAX_SUBSCRIBERS) {
            total.decrementAndGet();
            throw new TooManySubscribersException();
        }
        SseEmitter emitter = new SseEmitter(0L);
        List<SseEmitter> list = subscribers.computeIfAbsent(hackathonId, id -> new CopyOnWriteArrayList<>());
        list.add(emitter);
        Runnable remove = () -> {
            if (list.remove(emitter)) {
                total.decrementAndGet();
            }
        };
        emitter.onCompletion(remove);
        emitter.onTimeout(remove);
        emitter.onError(error -> remove.run());
        return emitter;
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void onChanged(ScoreboardChanged event) {
        send(subscribers.getOrDefault(event.hackathonId(), List.of()), SseEmitter.event().name("changed").data(""));
    }

    /** Keeps idle connections open through proxies that close silent streams. */
    @Scheduled(fixedRate = 25_000)
    public void heartbeat() {
        subscribers.values().forEach(list -> send(list, SseEmitter.event().comment("ping")));
    }

    private static void send(List<SseEmitter> emitters, SseEmitter.SseEventBuilder event) {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(event);
            } catch (IOException | IllegalStateException e) {
                log.debug("Dropping scoreboard subscriber: {}", e.getMessage());
                emitter.completeWithError(e);
            }
        }
    }
}
