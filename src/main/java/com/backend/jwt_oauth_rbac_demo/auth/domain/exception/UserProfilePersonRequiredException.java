package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserProfilePersonRequiredException extends DomainException {

	public UserProfilePersonRequiredException(String message) {
		super(message);
	}

	public UserProfilePersonRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
