package com.backend.jwt_oauth_rbac_demo.session.domain.port;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.JwtTokenClaims;

/**
 * Puerto de salida: validación de tokens de acceso JWT.
 *
 * Permite verificar que un token de acceso fue firmado por el backend
 * (misma clave secreta) y que no ha expirado. Si el token es inválido
 * (firma incorrecta, expirado o mal formado) se lanza una excepción.
 */
public abstract class JwtTokenPort {

	/**
	 * Valida un token de acceso JWT.
	 *
	 * @param token Valor firmado del JWT (sin el prefijo "Bearer ").
	 * @return Los claims decodificados y validados del token.
	 * @throws IllegalArgumentException si el token es nulo, está mal formado,
	 *                                  la firma no coincide o el token ha expirado.
	 */
	public abstract JwtTokenClaims validate(String token);
}
