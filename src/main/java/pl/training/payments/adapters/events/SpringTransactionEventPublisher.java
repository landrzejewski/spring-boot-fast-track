package pl.training.payments.adapters.events;

import org.springframework.context.ApplicationEventPublisher;
import pl.training.common.annotations.Adapter;
import pl.training.payments.application.TransactionAdded;
import pl.training.payments.application.TransactionEventPublisher;

@Adapter
class SpringTransactionEventPublisher implements TransactionEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    SpringTransactionEventPublisher(final ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publish(final TransactionAdded event) {
        applicationEventPublisher.publishEvent(event);
    }

}
