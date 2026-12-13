package com.backend.jwt_oauth_rbac_demo.shared.domain.event;

import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public abstract class DomainEvent {

	String eventId;
	Instant occurredAt;

	protected DomainEvent() {
		this.eventId = UUID.randomUUID().toString();
		this.occurredAt = Instant.now();
	}
}
