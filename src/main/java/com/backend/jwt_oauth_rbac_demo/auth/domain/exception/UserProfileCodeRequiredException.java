package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserProfileCodeRequiredException extends DomainException {

	public UserProfileCodeRequiredException(String message) {
		super(message);
	}

	public UserProfileCodeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
