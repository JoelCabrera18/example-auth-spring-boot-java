package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;

/**
 * Resultado de la rotación del refresh token.
 */
public record RotateRefreshTokenResult(

	RefreshToken refreshToken

) {

	public RotateRefreshTokenResult {
		if (refreshToken == null) {
			throw new IllegalArgumentException("El refresh token no puede ser nulo");
		}
	}
}
