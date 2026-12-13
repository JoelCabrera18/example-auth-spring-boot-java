package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;

/**
 * Resultado de la rotación del access token.
 */
public record RotateAccessTokenResult(

	AccessToken accessToken

) {

	public RotateAccessTokenResult {
		if (accessToken == null) {
			throw new IllegalArgumentException("El access token no puede ser nulo");
		}
	}
}
