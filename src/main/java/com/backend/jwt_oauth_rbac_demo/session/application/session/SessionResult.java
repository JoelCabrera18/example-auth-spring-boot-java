package com.backend.jwt_oauth_rbac_demo.session.application.session;

import java.time.Instant;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;

/**
 * Resultado del servicio de sesión: proyección plana de la sesión, sin secretos.
 *
 * No expone el agregado {@link com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session}
 * ni el hash del refresh token. Los campos son primitivos de transporte, así
 * que la respuesta JSON no lleva envoltorios {@code {"value": ...}}.
 */
public record SessionResult(

	SessionSummary session

) {

	public SessionResult {
		if (session == null) {
			throw new IllegalArgumentException("The session summary cannot be null");
		}
	}

	/**
	 * Resumen de datos de sesión para exposición a capas externas.
	 */
	public record SessionSummary(

		String sessionCode,
		SessionStatus status,
		AuthenticationType authenticationType,
		Instant createdAt,
		Instant expiresAt,
		Instant revokedAt

	) {

		public SessionSummary {
			if (sessionCode == null || sessionCode.isBlank()) {
				throw new IllegalArgumentException("The session code cannot be null or blank");
			}
			if (status == null) {
				throw new IllegalArgumentException("The session status cannot be null");
			}
			if (authenticationType == null) {
				throw new IllegalArgumentException("The authentication type cannot be null");
			}
			if (createdAt == null) {
				throw new IllegalArgumentException("The session creation date cannot be null");
			}
			if (expiresAt == null) {
				throw new IllegalArgumentException("The session expiration date cannot be null");
			}
		}
	}
}
