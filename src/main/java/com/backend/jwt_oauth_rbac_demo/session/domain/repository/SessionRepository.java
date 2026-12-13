package com.backend.jwt_oauth_rbac_demo.session.domain.repository;

import java.time.Instant;
import java.util.Optional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Puerto de salida: persistencia del agregado Session.
 */
public abstract class SessionRepository {

	public abstract Session create(Session session);

	public abstract Session update(Session session);

	public abstract Optional<Session> findByCode(Code sessionCode);

	/**
	 * Recupera la sesión con bloqueo de escritura para operaciones que la
	 * modifican (vincular o rotar refresh token, revocar).
	 */
	public abstract Optional<Session> findByCodeForUpdate(Code sessionCode);

	/**
	 * Consulta usada por el filtro de autenticación para confirmar que la
	 * sesión sigue activa en el instante dado y que el access token presentado
	 * es el vigente. Un access token rotado deja de ser aceptado.
	 */
	public abstract boolean isActive(Code sessionCode, Code accessTokenId, Instant at);
}
