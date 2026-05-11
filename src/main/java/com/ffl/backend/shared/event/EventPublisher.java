package com.ffl.backend.shared.event;

public interface EventPublisher {

    void publish(DomainEvent event);

}