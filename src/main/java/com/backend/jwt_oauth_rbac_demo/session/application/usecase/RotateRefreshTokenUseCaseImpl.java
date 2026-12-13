package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.HashPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.RefreshTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.SessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.RotateRefreshTokenCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.RotateRefreshTokenUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.RotateRefreshTokenResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.GeneratedRefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshTokenHash;

/**
 * Implementación del caso de uso de rotación de refresh token.
 *
 * Para una sesión ACTIVE con tokens vinculados, genera un nuevo refresh token
 * y su hash, vincula el nuevo hash en la sesión e invalida el anterior.
 */
@Service
public class RotateRefreshTokenUseCaseImpl extends RotateRefreshTokenUseCase {

	private final SessionRepository sessionRepository;
	private final RefreshTokenPort refreshTokenPort;
	private final HashPort hashPort;

	public RotateRefreshTokenUseCaseImpl(
		SessionRepository sessionRepository,
		RefreshTokenPort refreshTokenPort,
		HashPort hashPort
	) {
		if (sessionRepository == null) {
			throw new IllegalArgumentException("The session repository cannot be null");
		}
		if (refreshTokenPort == null) {
			throw new IllegalArgumentException("The refresh token port cannot be null");
		}
		if (hashPort == null) {
			throw new IllegalArgumentException("The hash port cannot be null");
		}
		this.sessionRepository = sessionRepository;
		this.refreshTokenPort = refreshTokenPort;
		this.hashPort = hashPort;
	}

	@Override
	@Transactional
	public RotateRefreshTokenResult execute(RotateRefreshTokenCommand command) {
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

		if (session.getRefreshTokenHash() == null) {
			throw new SessionTokensRequiredException(
				"La sesión todavía no tiene tokens vinculados"
			);
		}

		GeneratedRefreshToken generated = refreshTokenPort.generate();
		session.rotateRefreshToken(generated.hash());
		sessionRepository.update(session);

		return new RotateRefreshTokenResult(generated.token());
	}
}
