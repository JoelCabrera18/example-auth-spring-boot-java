package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class AvailabilityStateRequiredException extends DomainException {

	public AvailabilityStateRequiredException(String message) {
		super(message);
	}

	public AvailabilityStateRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
