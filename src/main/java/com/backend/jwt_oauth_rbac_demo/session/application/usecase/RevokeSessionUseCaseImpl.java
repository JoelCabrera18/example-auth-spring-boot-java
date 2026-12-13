package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidRefreshTokenException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.HashPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.SessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.RevokeSessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.RevokeSessionUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.RevokeSessionResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;

/**
 * Implementación del caso de uso de revocación de sesión.
 *
 * Verifica que la sesión esté ACTIVE y que el refresh token presentado
 * corresponda al hash almacenado, y luego la lleva al estado terminal REVOKED.
 */
@Service
public class RevokeSessionUseCaseImpl extends RevokeSessionUseCase {

	private final SessionRepository sessionRepository;
	private final HashPort hashPort;

	public RevokeSessionUseCaseImpl(SessionRepository sessionRepository, HashPort hashPort) {
		if (sessionRepository == null) {
			throw new IllegalArgumentException("The session repository cannot be null");
		}
		if (hashPort == null) {
			throw new IllegalArgumentException("The hash port cannot be null");
		}
		this.sessionRepository = sessionRepository;
		this.hashPort = hashPort;
	}

	@Override
	@Transactional
	public RevokeSessionResult execute(RevokeSessionCommand command) {
		if (command == null) {
			throw new IllegalArgumentException("The command cannot be null");
		}

		Session session = sessionRepository.findByCodeForUpdate(command.sessionCode())
			.orElseThrow(() -> new SessionNotFoundException(
				"No se encontró la sesión con código " + command.sessionCode()
			));

		if (!session.getStatus().isActive()) {
			throw new SessionNotActiveException(
				"La sesión " + command.sessionCode() + " no está activa (estado actual: " + session.getStatus() + ")"
			);
		}

		if (!session.verifyRefreshToken(command.refreshToken(), hashPort)) {
			throw new InvalidRefreshTokenException(
				"El refresh token presentado no corresponde al hash almacenado"
			);
		}

		Instant revokedAt = Instant.now();
		session.revoke(revokedAt);
		sessionRepository.update(session);

		return new RevokeSessionResult(session.getSessionCode(), session.getStatus(), revokedAt);
	}
}
