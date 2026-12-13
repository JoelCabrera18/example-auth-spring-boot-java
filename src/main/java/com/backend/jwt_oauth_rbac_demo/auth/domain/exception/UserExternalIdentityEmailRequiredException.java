package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserExternalIdentityEmailRequiredException extends DomainException {

	public UserExternalIdentityEmailRequiredException(String message) {
		super(message);
	}

	public UserExternalIdentityEmailRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
