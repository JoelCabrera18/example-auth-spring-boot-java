package com.backend.jwt_oauth_rbac_demo.auth.domain.event;

import com.backend.jwt_oauth_rbac_demo.shared.domain.event.DomainEvent;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class UserAuthenticatedEvent extends DomainEvent {

	String profileId;
	String email;

	public UserAuthenticatedEvent(String profileId, String email) {
		super();
		this.profileId = profileId;
		this.email = email;
	}
}
