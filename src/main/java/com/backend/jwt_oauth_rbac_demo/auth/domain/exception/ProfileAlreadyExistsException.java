package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class ProfileAlreadyExistsException extends DomainException {

	public ProfileAlreadyExistsException(String message) {
		super(message);
	}

	public ProfileAlreadyExistsException(String message, Throwable cause) {
		super(message, cause);
	}
}
