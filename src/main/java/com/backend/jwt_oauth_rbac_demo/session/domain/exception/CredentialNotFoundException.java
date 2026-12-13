package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

/**
 * La credencial buscada no existe en el sistema.
 */
public class CredentialNotFoundException extends DomainException {

	public CredentialNotFoundException(String message) {
		super(message);
	}
}
