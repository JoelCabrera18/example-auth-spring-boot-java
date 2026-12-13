package com.backend.jwt_oauth_rbac_demo.session.application.session;

import java.time.Instant;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Resultado del servicio de sesión: proyección plana de la sesión, sin secretos.
 *
 * No expone el agregado {@link com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session}
 * ni el hash del refresh token.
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

		Code sessionCode,
		SessionStatus status,
		AuthenticationType authenticationType,
		Instant createdAt,
		Instant expiresAt,
		Instant revokedAt

	) {

		public SessionSummary {
			if (sessionCode == null) {
				throw new IllegalArgumentException("The session code cannot be null");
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
