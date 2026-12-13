package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class PersonAvailabilityStateRequiredException extends DomainException {

	public PersonAvailabilityStateRequiredException(String message) {
		super(message);
	}

	public PersonAvailabilityStateRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
