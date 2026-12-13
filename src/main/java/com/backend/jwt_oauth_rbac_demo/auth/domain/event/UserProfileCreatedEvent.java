package com.backend.jwt_oauth_rbac_demo.auth.domain.event;

import com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration.Role;
import com.backend.jwt_oauth_rbac_demo.shared.domain.event.DomainEvent;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class UserProfileCreatedEvent extends DomainEvent {

	String profileId;
	String email;
	AuthenticationType authenticationType;
	Role role;

	public UserProfileCreatedEvent(String profileId, String email, AuthenticationType authenticationType, Role role) {
		super();
		this.profileId = profileId;
		this.email = email;
		this.authenticationType = authenticationType;
		this.role = role;
	}
}
