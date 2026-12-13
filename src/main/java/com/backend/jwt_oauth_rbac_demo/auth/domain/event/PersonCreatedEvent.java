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
public class PersonCreatedEvent extends DomainEvent {

	String personId;
	String email;

	public PersonCreatedEvent(String personId, String email) {
		super();
		this.personId = personId;
		this.email = email;
	}
}
