package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Comando para rotar el hash del refresh token vigente de una sesión.
 */
public record RotateRefreshTokenCommand(

	Code sessionCode

) {

	public RotateRefreshTokenCommand {
		if (sessionCode == null) {
			throw new IllegalArgumentException("El código de la sesión no puede ser nulo");
		}
	}
}
