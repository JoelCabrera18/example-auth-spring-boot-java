package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionTokensRequiredException extends DomainException {

	public SessionTokensRequiredException(String message) {
		super(message);
	}

	public SessionTokensRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
