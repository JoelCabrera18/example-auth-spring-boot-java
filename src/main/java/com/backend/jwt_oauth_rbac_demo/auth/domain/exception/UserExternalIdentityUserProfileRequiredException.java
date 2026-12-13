package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserExternalIdentityUserProfileRequiredException extends DomainException {

	public UserExternalIdentityUserProfileRequiredException(String message) {
		super(message);
	}

	public UserExternalIdentityUserProfileRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
