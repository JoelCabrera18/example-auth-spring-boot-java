package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserProfileEmailRequiredException extends DomainException {

	public UserProfileEmailRequiredException(String message) {
		super(message);
	}

	public UserProfileEmailRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
