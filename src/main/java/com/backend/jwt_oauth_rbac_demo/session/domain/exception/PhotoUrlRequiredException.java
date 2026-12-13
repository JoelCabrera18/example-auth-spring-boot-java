package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class PhotoUrlRequiredException extends DomainException {

	public PhotoUrlRequiredException(String message) {
		super(message);
	}

	public PhotoUrlRequiredException(String message, Throwable cause) {
		super(message, cause);
	}
}
