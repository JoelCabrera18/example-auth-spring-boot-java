package com.backend.jwt_oauth_rbac_demo.session.domain.port;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessTokenClaims;

/**
 * Puerto de salida: emisión del token de acceso firmado por el backend.
 */
public abstract class AccessTokenPort {

	public abstract AccessToken issue(AccessTokenClaims claims);
}
