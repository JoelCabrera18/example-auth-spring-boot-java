package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserProfileAuthenticationTypeRequiredException extends DomainException {

	public UserProfileAuthenticationTypeRequiredException(String message) {
		super(message);
	}

	public UserProfileAuthenticationTypeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
