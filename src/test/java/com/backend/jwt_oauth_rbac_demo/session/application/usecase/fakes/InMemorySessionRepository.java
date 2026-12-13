package com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.SessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Implementación en memoria de {@link SessionRepository} para pruebas de unidad.
 */
public class InMemorySessionRepository extends SessionRepository {

	private final Map<Code, Session> byCode = new HashMap<>();

	public void add(Session session) {
		byCode.put(session.getSessionCode(), session);
	}

	@Override
	public Session create(Session session) {
		byCode.put(session.getSessionCode(), session);
		return session;
	}

	@Override
	public Session update(Session session) {
		byCode.put(session.getSessionCode(), session);
		return session;
	}

	@Override
	public Optional<Session> findByCode(Code sessionCode) {
		return Optional.ofNullable(byCode.get(sessionCode));
	}

	@Override
	public Optional<Session> findByCodeForUpdate(Code sessionCode) {
		return findByCode(sessionCode);
	}

	@Override
	public boolean isActive(Code sessionCode, Code accessTokenId, Instant at) {
		Session session = byCode.get(sessionCode);
		if (session == null) {
			return false;
		}
		return session.isActiveAt(at)
			&& session.getAccessTokenId() != null
			&& session.getAccessTokenId().equals(accessTokenId);
	}
}
