package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result;

import java.time.Instant;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;

public record GenerateTokensResult(

	AccessToken accessToken,
	RefreshToken refreshToken,
	Instant sessionExpiresAt

) {

	public GenerateTokensResult {
		if (accessToken == null) {
			throw new IllegalArgumentException("The access token cannot be null");
		}
		if (refreshToken == null) {
			throw new IllegalArgumentException("The refresh token cannot be null");
		}
		if (sessionExpiresAt == null) {
			throw new IllegalArgumentException("The session expiration cannot be null");
		}
	}
}
