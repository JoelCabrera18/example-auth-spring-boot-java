package com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes;

import com.backend.jwt_oauth_rbac_demo.session.domain.port.RefreshTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.GeneratedRefreshToken;

/**
 * Puerto de generación de refresh token falso para pruebas de unidad.
 */
public class FakeRefreshTokenPort extends RefreshTokenPort {

	private GeneratedRefreshToken generated;

	public void setGenerated(GeneratedRefreshToken generated) {
		this.generated = generated;
	}

	@Override
	public GeneratedRefreshToken generate() {
		return generated;
	}
}
