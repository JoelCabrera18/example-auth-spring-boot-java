package com.backend.jwt_oauth_rbac_demo.session.domain.exception;

/**
 * El solicitante autenticado no es dueño de la sesión a la que intenta acceder.
 */
public class SessionAccessDeniedException extends DomainException {

	public SessionAccessDeniedException(String message) {
		super(message);
	}
}
