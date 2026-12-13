package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserExternalIdentityCodeRequiredException extends DomainException {

	public UserExternalIdentityCodeRequiredException(String message) {
		super(message);
	}

	public UserExternalIdentityCodeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
