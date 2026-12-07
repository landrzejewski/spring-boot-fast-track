package pl.training.payments.adapters.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Tag(name = "Transactions")
@RestController
class TransactionStreamRestController {

    private final SseTransactionBroadcaster broadcaster;

    TransactionStreamRestController(final SseTransactionBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @Operation(summary = "Strumień nowych transakcji (Server-Sent Events)")
    @GetMapping(path = "api/cards/transactions/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    SseEmitter stream() {
        return broadcaster.subscribe();
    }

}
