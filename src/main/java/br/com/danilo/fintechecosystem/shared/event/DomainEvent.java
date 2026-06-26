package br.com.danilo.fintechecosystem.shared.event;

import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {

    UUID eventId();

    String aggregateId();

    String eventType();

    Instant occurredAt();
}
