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
public class PersonUpdatedEvent extends DomainEvent {

	String personId;
	String field;

	public PersonUpdatedEvent(String personId, String field) {
		super();
		this.personId = personId;
		this.field = field;
	}
}
