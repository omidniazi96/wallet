package ir.omid.wallet.common;

import ir.omid.wallet.common.EventPublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class InternalEventPublisher implements EventPublisher {
    private final ApplicationEventPublisher applicationEventPublisher;

    public InternalEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publish(Object event) {
        applicationEventPublisher.publishEvent(event);
    }
}
