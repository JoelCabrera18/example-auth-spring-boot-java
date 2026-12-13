package com.backend.jwt_oauth_rbac_demo.session.domain.port;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.GeneratedRefreshToken;

/**
 * Puerto de salida: generación de refresh tokens opacos de alta entropía
 * junto con su hash para almacenamiento.
 */
public abstract class RefreshTokenPort {

	public abstract GeneratedRefreshToken generate();
}
