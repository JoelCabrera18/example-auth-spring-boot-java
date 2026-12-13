package com.backend.jwt_oauth_rbac_demo.session.domain.event;

import com.backend.jwt_oauth_rbac_demo.shared.domain.event.DomainEvent;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SessionRefreshTokenRotatedEvent extends DomainEvent {

	String sessionCode;


	public SessionRefreshTokenRotatedEvent(String sessionCode) {
		super();
		this.sessionCode = sessionCode;
	}
}
