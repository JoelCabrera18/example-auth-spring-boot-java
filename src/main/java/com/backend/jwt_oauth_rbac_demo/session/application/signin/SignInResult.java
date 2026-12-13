package com.backend.jwt_oauth_rbac_demo.session.application.signin;

import java.time.Instant;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;

/**
 * Resultado del inicio de sesión: proyección mínima de la sesión del usuario.
 *
 * No expone el agregado Session ni las entidades de apoyo; solo el código de
 * usuario y los datos personales mínimos, el código y los datos de la sesión,
 * y la información de los tokens emitidos.
 *
 * Todos los campos son primitivos de transporte: los value objects del dominio
 * se convierten aquí, de modo que la respuesta JSON no lleva envoltorios
 * {@code {"value": ...}}.
 */
public record SignInResult(

	UserSummary user,
	SessionSummary session,
	TokenSummary tokens

) {

	public SignInResult {
		if (user == null) {
			throw new IllegalArgumentException("The user summary cannot be null");
		}
		if (session == null) {
			throw new IllegalArgumentException("The session summary cannot be null");
		}
		if (tokens == null) {
			throw new IllegalArgumentException("The token summary cannot be null");
		}
	}

	/**
	 * Código de usuario y datos personales mínimos.
	 */
	public record UserSummary(

		String userCode,
		String firstName,
		String lastName,
		String email

	) {

		public UserSummary {
			requireText(userCode, "The user code cannot be null or blank");
			requireText(firstName, "The first name cannot be null or blank");
			requireText(lastName, "The last name cannot be null or blank");
			requireText(email, "The email cannot be null or blank");
		}
	}

	/**
	 * Código y datos de la sesión.
	 */
	public record SessionSummary(

		String sessionCode,
		SessionStatus status,
		AuthenticationType authenticationType,
		Instant createdAt,
		Instant expiresAt

	) {

		public SessionSummary {
			requireText(sessionCode, "The session code cannot be null or blank");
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

	/**
	 * Información de los tokens emitidos.
	 *
	 * El access token viaja como valor firmado, con su identificador y sus
	 * fechas de emisión y expiración. El refresh token es opaco y no tiene
	 * expiración propia: vive mientras la sesión esté activa, por lo que expira
	 * en refreshTokenExpiresAt.
	 */
	public record TokenSummary(

		String tokenType,
		String accessToken,
		String accessTokenId,
		Instant accessTokenIssuedAt,
		Instant accessTokenExpiresAt,
		String refreshToken,
		Instant refreshTokenExpiresAt

	) {

		public static final String BEARER = "Bearer";

		public TokenSummary {
			requireText(tokenType, "The token type cannot be null or blank");
			requireText(accessToken, "The access token cannot be null or blank");
			requireText(accessTokenId, "The access token id cannot be null or blank");
			if (accessTokenIssuedAt == null) {
				throw new IllegalArgumentException("The access token issue date cannot be null");
			}
			if (accessTokenExpiresAt == null) {
				throw new IllegalArgumentException("The access token expiration date cannot be null");
			}
			requireText(refreshToken, "The refresh token cannot be null or blank");
			if (refreshTokenExpiresAt == null) {
				throw new IllegalArgumentException("The refresh token expiration date cannot be null");
			}
		}
	}

	private static void requireText(String value, String message) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(message);
		}
	}
}
