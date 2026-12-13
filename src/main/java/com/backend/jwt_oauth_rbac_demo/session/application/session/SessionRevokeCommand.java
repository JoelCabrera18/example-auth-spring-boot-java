package com.backend.jwt_oauth_rbac_demo.session.application.session;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;

/**
 * Comando de revocación de sesión: requiere el código de sesión y el refresh
 * token como prueba de posesión.
 */
public record SessionRevokeCommand(

	Code sessionCode,
	RefreshToken refreshToken

) {

	public SessionRevokeCommand {
		if (sessionCode == null) {
			throw new IllegalArgumentException("The session code cannot be null");
		}
		if (refreshToken == null) {
			throw new IllegalArgumentException("The refresh token cannot be null");
		}
	}
}
