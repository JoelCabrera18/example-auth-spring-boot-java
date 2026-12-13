package com.backend.jwt_oauth_rbac_demo.session.application.signin;

import java.time.Instant;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;

/**
 * Resultado del inicio de sesión: proyección mínima de la sesión del usuario.
 *
 * No expone el agregado Session ni las entidades de apoyo; solo el código de
 * usuario y los datos personales mínimos, el código y los datos de la sesión,
 * y la información de los tokens emitidos.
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

		Code userCode,
		Name firstName,
		Name lastName,
		Email email

	) {

		public UserSummary {
			if (userCode == null) {
				throw new IllegalArgumentException("The user code cannot be null");
			}
			if (firstName == null) {
				throw new IllegalArgumentException("The first name cannot be null");
			}
			if (lastName == null) {
				throw new IllegalArgumentException("The last name cannot be null");
			}
			if (email == null) {
				throw new IllegalArgumentException("The email cannot be null");
			}
		}
	}

	/**
	 * Código y datos de la sesión.
	 */
	public record SessionSummary(

		Code sessionCode,
		SessionStatus status,
		AuthenticationType authenticationType,
		Instant createdAt,
		Instant expiresAt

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

	/**
	 * Información de los tokens emitidos.
	 *
	 * El access token lleva su valor firmado, su identificador, la sesión a la
	 * que pertenece y sus fechas de emisión y expiración. El refresh token es
	 * opaco y no tiene expiración propia: vive mientras la sesión esté activa,
	 * por lo que expira en refreshTokenExpiresAt.
	 */
	public record TokenSummary(

		String tokenType,
		AccessToken accessToken,
		RefreshToken refreshToken,
		Instant refreshTokenExpiresAt

	) {

		public static final String BEARER = "Bearer";

		public TokenSummary {
			if (tokenType == null || tokenType.isBlank()) {
				throw new IllegalArgumentException("The token type cannot be null or blank");
			}
			if (accessToken == null) {
				throw new IllegalArgumentException("The access token cannot be null");
			}
			if (refreshToken == null) {
				throw new IllegalArgumentException("The refresh token cannot be null");
			}
			if (refreshTokenExpiresAt == null) {
				throw new IllegalArgumentException("The refresh token expiration date cannot be null");
			}
		}
	}
}
