package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import java.time.Instant;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.AccessTokenRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidAccessTokenException;

/**
 * Token de acceso firmado por el backend.
 *
 * @param value      JWT firmado.
 * @param tokenId    Identificador único del token (claim jti).
 * @param sessionCode Código de la sesión a la que pertenece.
 * @param issuedAt   Instante de emisión.
 * @param expiresAt  Instante de expiración.
 */
public record AccessToken(String value, Code tokenId, Code sessionCode, Instant issuedAt, Instant expiresAt) {

	public AccessToken {
		if (value == null || value.isBlank()) {
			throw new AccessTokenRequiredException("El valor del access token no puede ser nulo ni vacío");
		}
		if (tokenId == null) {
			throw new CodeRequiredException("El identificador del access token no puede ser nulo");
		}
		if (sessionCode == null) {
			throw new CodeRequiredException("El código de sesión del access token no puede ser nulo");
		}
		if (issuedAt == null || expiresAt == null) {
			throw new InvalidAccessTokenException("Las fechas de emisión y expiración del access token son obligatorias");
		}
		if (!expiresAt.isAfter(issuedAt)) {
			throw new InvalidAccessTokenException("El access token debe expirar después de su emisión");
		}
	}

	@Override
	public String toString() {
		return "AccessToken[tokenId=" + tokenId + ", sessionCode=" + sessionCode + ", issuedAt=" + issuedAt + ", expiresAt=" + expiresAt + "]";
	}
}
