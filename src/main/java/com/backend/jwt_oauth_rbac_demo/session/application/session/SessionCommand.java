package com.backend.jwt_oauth_rbac_demo.session.application.session;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Comando de consulta de sesión por su código de negocio.
 */
public record SessionCommand(

	Code sessionCode

) {

	public SessionCommand {
		if (sessionCode == null) {
			throw new IllegalArgumentException("The session code cannot be null");
		}
	}
}
