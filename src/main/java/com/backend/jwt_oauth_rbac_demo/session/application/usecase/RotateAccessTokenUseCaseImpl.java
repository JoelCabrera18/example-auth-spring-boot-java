package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import java.time.Instant;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensAlreadyBoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.AccessTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.SessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.RotateAccessTokenCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.RotateAccessTokenUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.RotateAccessTokenResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessTokenClaims;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Implementación del caso de uso de rotación de access token.
 *
 * Para una sesión ACTIVE con tokens vinculados, emite un nuevo token de acceso
 * firmado por el backend y lo vincula en la sesión, invalidando el anterior.
 */
public class RotateAccessTokenUseCaseImpl extends RotateAccessTokenUseCase {

	private static final long ACCESS_TOKEN_TTL_SECONDS = 900;

	private final SessionRepository sessionRepository;
	private final AccessTokenPort accessTokenPort;

	public RotateAccessTokenUseCaseImpl(
		SessionRepository sessionRepository,
		AccessTokenPort accessTokenPort
	) {
		if (sessionRepository == null) {
			throw new IllegalArgumentException("The session repository cannot be null");
		}
		if (accessTokenPort == null) {
			throw new IllegalArgumentException("The access token port cannot be null");
		}
		this.sessionRepository = sessionRepository;
		this.accessTokenPort = accessTokenPort;
	}

	@Override
	public RotateAccessTokenResult execute(RotateAccessTokenCommand command) {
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

		Instant now = Instant.now();
		Code tokenId = Code.of(java.util.UUID.randomUUID().toString());

		AccessTokenClaims claims = new AccessTokenClaims(
			session.getSessionCode(),
			session.getSessionCode(),
			tokenId,
			session.getAuthenticationType(),
			now,
			session.getExpiresAt()
		);

		AccessToken newAccessToken = accessTokenPort.issue(claims);

		session.rotateAccessToken(newAccessToken);
		sessionRepository.update(session);

		return new RotateAccessTokenResult(newAccessToken);
	}
}
