package com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes;

import com.backend.jwt_oauth_rbac_demo.session.domain.port.AccessTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessTokenClaims;

/**
 * Puerto de emisión de access token falso para pruebas de unidad.
 */
public class FakeAccessTokenPort extends AccessTokenPort {

	private AccessTokenClaims lastClaims;
	private AccessToken issuedToken;

	public void setIssuedToken(AccessToken issuedToken) {
		this.issuedToken = issuedToken;
	}

	public AccessTokenClaims lastClaims() {
		return lastClaims;
	}

	@Override
	public AccessToken issue(AccessTokenClaims claims) {
		this.lastClaims = claims;
		return issuedToken;
	}
}
