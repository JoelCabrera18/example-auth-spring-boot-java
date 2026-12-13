package com.backend.jwt_oauth_rbac_demo.session.domain.event;

import com.backend.jwt_oauth_rbac_demo.shared.domain.event.DomainEvent;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SessionStartedEvent extends DomainEvent {

	String sessionCode;
	Long personId;
	Long credentialId;
	AuthenticationType authenticationType;


	public SessionStartedEvent(String sessionCode, Long personId, Long credentialId, AuthenticationType authenticationType) {
		super();
		this.sessionCode = sessionCode;
		this.personId = personId;
		this.credentialId = credentialId;
		this.authenticationType = authenticationType;
	}
}
