package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

/**
 * La credencial no pertenece a la persona indicada.
 */
public class CredentialPersonMismatchException extends DomainException {

	public CredentialPersonMismatchException(String message) {
		super(message);
	}
}
