package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class AccessTokenRequiredException extends DomainException {

	public AccessTokenRequiredException(String message) {
		super(message);
	}

	public AccessTokenRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
