package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserExternalIdentityAuthenticationTypeRequiredException extends DomainException {

	public UserExternalIdentityAuthenticationTypeRequiredException(String message) {
		super(message);
	}

	public UserExternalIdentityAuthenticationTypeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
