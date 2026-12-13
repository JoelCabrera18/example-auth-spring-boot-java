package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

public class DomainException extends RuntimeException {

	public DomainException(String message) {
		super(message);
	}

	public DomainException(String message, Throwable cause) {
		super(message, cause);
	}
}
