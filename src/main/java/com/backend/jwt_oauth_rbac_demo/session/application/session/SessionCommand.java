package com.backend.jwt_oauth_rbac_demo.session.application.session;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Comando de consulta de sesión por su código de negocio.
 *
 * Lleva también el código de la persona autenticada que consulta: la sesión
 * solo se entrega a su dueño.
 */
public record SessionCommand(

	Code sessionCode,
	Code requesterPersonCode

) {

	public SessionCommand {
		if (sessionCode == null) {
			throw new IllegalArgumentException("The session code cannot be null");
		}
		if (requesterPersonCode == null) {
			throw new IllegalArgumentException("The requester person code cannot be null");
		}
	}
}
