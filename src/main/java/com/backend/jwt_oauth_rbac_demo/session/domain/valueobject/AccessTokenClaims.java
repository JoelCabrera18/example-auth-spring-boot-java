package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import java.time.Instant;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.AuthenticationTypeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidAccessTokenException;

/**
 * Contenido que el backend firma en el token de acceso.
 *
 * @param subject            Código de la persona autenticada (claim sub).
 * @param sessionCode        Código de la sesión (claim sid).
 * @param tokenId            Identificador único del token (claim jti).
 * @param authenticationType Origen de la autenticación que abrió la sesión.
 * @param issuedAt           Instante de emisión.
 * @param expiresAt          Instante de expiración.
 */
public record AccessTokenClaims(
	Code subject,
	Code sessionCode,
	Code tokenId,
	AuthenticationType authenticationType,
	Instant issuedAt,
	Instant expiresAt
) {

	public AccessTokenClaims {
		if (subject == null) {
			throw new CodeRequiredException("El subject del access token no puede ser nulo");
		}
		if (sessionCode == null) {
			throw new CodeRequiredException("El código de sesión del access token no puede ser nulo");
		}
		if (tokenId == null) {
			throw new CodeRequiredException("El identificador del access token no puede ser nulo");
		}
		if (authenticationType == null) {
			throw new AuthenticationTypeRequiredException("El tipo de autenticación del access token no puede ser nulo");
		}
		if (issuedAt == null || expiresAt == null) {
			throw new InvalidAccessTokenException("Las fechas de emisión y expiración del access token son obligatorias");
		}
		if (!expiresAt.isAfter(issuedAt)) {
			throw new InvalidAccessTokenException("El access token debe expirar después de su emisión");
		}
	}
}
