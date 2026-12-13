package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserExternalIdentityIdRequiredException extends DomainException {

	public UserExternalIdentityIdRequiredException(String message) {
		super(message);
	}

	public UserExternalIdentityIdRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
