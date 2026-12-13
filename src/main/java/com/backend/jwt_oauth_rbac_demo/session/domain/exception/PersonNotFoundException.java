package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

/**
 * La persona buscada no existe en el sistema.
 */
public class PersonNotFoundException extends DomainException {

	public PersonNotFoundException(String message) {
		super(message);
	}
}
