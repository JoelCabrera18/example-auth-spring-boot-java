package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Comando para rotar el access token vigente de una sesión.
 */
public record RotateAccessTokenCommand(

	Code sessionCode

) {

	public RotateAccessTokenCommand {
		if (sessionCode == null) {
			throw new IllegalArgumentException("El código de la sesión no puede ser nulo");
		}
	}
}
