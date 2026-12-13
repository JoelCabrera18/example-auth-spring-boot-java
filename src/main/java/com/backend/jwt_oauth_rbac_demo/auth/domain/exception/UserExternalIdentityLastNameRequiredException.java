package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserExternalIdentityLastNameRequiredException extends DomainException {

	public UserExternalIdentityLastNameRequiredException(String message) {
		super(message);
	}

	public UserExternalIdentityLastNameRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
