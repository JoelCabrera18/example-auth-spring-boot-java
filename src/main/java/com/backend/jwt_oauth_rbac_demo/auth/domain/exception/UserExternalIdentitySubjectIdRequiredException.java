package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class UserExternalIdentitySubjectIdRequiredException extends DomainException {

	public UserExternalIdentitySubjectIdRequiredException(String message) {
		super(message);
	}

	public UserExternalIdentitySubjectIdRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
