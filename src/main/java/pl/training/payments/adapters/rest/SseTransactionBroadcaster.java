package pl.training.payments.adapters.rest;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import pl.training.payments.application.TransactionAdded;

import java.io.IOException;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.springframework.transaction.event.TransactionPhase.AFTER_COMMIT;

@Component
class SseTransactionBroadcaster {

    private static final long TIMEOUT = Duration.ofMinutes(30).toMillis();

    private final Set<SseEmitter> emitters = ConcurrentHashMap.newKeySet();
    private final CardRestMapper mapper;

    SseTransactionBroadcaster(final CardRestMapper mapper) {
        this.mapper = mapper;
    }

    SseEmitter subscribe() {
        var emitter = new SseEmitter(TIMEOUT);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(emitter::complete);
        emitter.onError(error -> emitters.remove(emitter));
        try {
            emitter.send(SseEmitter.event().comment("connected"));
        } catch (IOException exception) {
            emitters.remove(emitter);
        }
        return emitter;
    }

    @TransactionalEventListener(phase = AFTER_COMMIT, fallbackExecution = true)
    void onTransactionAdded(final TransactionAdded event) {
        var response = mapper.toResponse(event);
        emitters.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event()
                        .name("transaction")
                        .id(response.transactionId())
                        .data(response, MediaType.APPLICATION_JSON));
            } catch (IOException | IllegalStateException exception) {
                emitters.remove(emitter);
            }
        });
    }

}
