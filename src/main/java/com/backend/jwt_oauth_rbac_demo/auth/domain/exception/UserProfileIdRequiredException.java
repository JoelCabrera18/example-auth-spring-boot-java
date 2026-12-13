package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserProfileIdRequiredException extends DomainException {

	public UserProfileIdRequiredException(String message) {
		super(message);
	}

	public UserProfileIdRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
