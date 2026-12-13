package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;

public record RevokeSessionCommand(

	Code sessionCode,
	RefreshToken refreshToken

) {

	public RevokeSessionCommand {
		if (sessionCode == null) {
			throw new IllegalArgumentException("The session code cannot be null");
		}
		if (refreshToken == null) {
			throw new IllegalArgumentException("The refresh token cannot be null");
		}
	}
}
