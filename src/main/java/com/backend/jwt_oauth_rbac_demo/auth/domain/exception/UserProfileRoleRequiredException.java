package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserProfileRoleRequiredException extends DomainException {

	public UserProfileRoleRequiredException(String message) {
		super(message);
	}

	public UserProfileRoleRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
