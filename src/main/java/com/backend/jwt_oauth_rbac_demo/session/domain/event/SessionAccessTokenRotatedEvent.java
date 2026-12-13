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
public class SessionAccessTokenRotatedEvent extends DomainEvent {

	String sessionCode;
	String accessTokenId;


	public SessionAccessTokenRotatedEvent(String sessionCode, String accessTokenId) {
		super();
		this.sessionCode = sessionCode;
		this.accessTokenId = accessTokenId;
	}
}
