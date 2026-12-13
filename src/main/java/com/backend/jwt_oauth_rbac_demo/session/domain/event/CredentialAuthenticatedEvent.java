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
public class CredentialAuthenticatedEvent extends DomainEvent {

	String credentialCode;
	String email;
	AuthenticationType authenticationType;


	public CredentialAuthenticatedEvent(String credentialCode, String email, AuthenticationType authenticationType) {
		super();
		this.credentialCode = credentialCode;
		this.email = email;
		this.authenticationType = authenticationType;
	}
}
