package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class CredentialCodeRequiredException extends DomainException {

	public CredentialCodeRequiredException(String message) {
		super(message);
	}

	public CredentialCodeRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
