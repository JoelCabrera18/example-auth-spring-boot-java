package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import java.time.Instant;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;

/**
 * Contenido decodificado y validado de un JWT de access token.
 *
 * Contiene los claims que el backend firmó al emitir el token:
 * {@code sub} (personCode), {@code sid} (sessionCode), {@code jti} (tokenId),
 * el tipo de autenticación y las fechas de emisión y expiración.
 */
public record JwtTokenClaims(

	Code subject,
	Code sessionCode,
	Code tokenId,
	AuthenticationType authenticationType,
	Instant issuedAt,
	Instant expiresAt

) {

	public JwtTokenClaims {
		if (subject == null) {
			throw new IllegalArgumentException("El subject no puede ser nulo");
		}
		if (sessionCode == null) {
			throw new IllegalArgumentException("El sessionCode no puede ser nulo");
		}
		if (tokenId == null) {
			throw new IllegalArgumentException("El tokenId no puede ser nulo");
		}
		if (authenticationType == null) {
			throw new IllegalArgumentException("El authenticationType no puede ser nulo");
		}
		if (issuedAt == null || expiresAt == null) {
			throw new IllegalArgumentException("Las fechas de emisión y expiración son obligatorias");
		}
		if (!expiresAt.isAfter(issuedAt)) {
			throw new IllegalArgumentException("La expiración debe ser posterior a la emisión");
		}
	}
}
