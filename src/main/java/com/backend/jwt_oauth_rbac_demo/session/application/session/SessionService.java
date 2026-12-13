package com.backend.jwt_oauth_rbac_demo.session.application.session;

/**
 * Contrato del servicio de aplicación de sesión.
 *
 * Expone operaciones de consulta y gestión de sesión sobre el agregado
 * {@link com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session}, sin
 * depender del flujo de inicio de sesión ({@code SignInService}) ni del caso
 * de uso de creación de sesión.
 */
public abstract class SessionService {

	public abstract SessionResult findOne(SessionCommand command);

	/**
	 * Revoca una sesión activa. Requiere el refresh token como prueba de
	 * posesión.
	 *
	 * @return el resumen de la sesión ya revocada (estado REVOKED).
	 */
	public abstract SessionResult revoke(SessionRevokeCommand command);
}
