package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class SessionTokensAlreadyBoundException extends DomainException {

	public SessionTokensAlreadyBoundException(String message) {
		super(message);
	}

	public SessionTokensAlreadyBoundException(String message, Throwable cause) {
		super(message, cause);
	}
}
