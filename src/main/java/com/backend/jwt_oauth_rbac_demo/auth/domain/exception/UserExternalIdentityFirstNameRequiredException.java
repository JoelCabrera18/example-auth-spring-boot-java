package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserExternalIdentityFirstNameRequiredException extends DomainException {

	public UserExternalIdentityFirstNameRequiredException(String message) {
		super(message);
	}

	public UserExternalIdentityFirstNameRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
