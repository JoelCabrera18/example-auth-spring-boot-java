package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

public class InvalidPhotoUrlException extends DomainException {

	public InvalidPhotoUrlException(String message) {
		super(message);
	}

	public InvalidPhotoUrlException(String message, Throwable cause) {
		super(message, cause);
	}
}
