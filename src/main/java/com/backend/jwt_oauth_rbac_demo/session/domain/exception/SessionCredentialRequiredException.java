package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionCredentialRequiredException extends DomainException {

	public SessionCredentialRequiredException(String message) {
		super(message);
	}

	public SessionCredentialRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
