package com.backend.jwt_oauth_rbac_demo.session.domain.event;

import com.backend.jwt_oauth_rbac_demo.shared.domain.event.DomainEvent;

import java.time.Instant;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SessionRevokedEvent extends DomainEvent {

	String sessionCode;
	Instant revokedAt;


	public SessionRevokedEvent(String sessionCode, Instant revokedAt) {
		super();
		this.sessionCode = sessionCode;
		this.revokedAt = revokedAt;
	}
}
