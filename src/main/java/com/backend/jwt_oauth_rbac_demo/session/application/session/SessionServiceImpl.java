package com.backend.jwt_oauth_rbac_demo.session.application.session;

import org.springframework.stereotype.Service;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.SessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.RevokeSessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.RevokeSessionUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.RevokeSessionResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Implementación del servicio de aplicación de sesión.
 *
 * Consulta el agregado Session por su código de negocio y delega la revocación
 * en el caso de uso de dominio {@link RevokeSessionUseCase}. No depende del
 * flujo de inicio de sesión ({@code SignInService}) ni del caso de uso de
 * creación de sesión.
 */
@Service
public class SessionServiceImpl extends SessionService {

	private final SessionRepository sessionRepository;
	private final RevokeSessionUseCase revokeSessionUseCase;

	public SessionServiceImpl(
		SessionRepository sessionRepository,
		RevokeSessionUseCase revokeSessionUseCase
	) {
		if (sessionRepository == null) {
			throw new IllegalArgumentException("The session repository cannot be null");
		}
		if (revokeSessionUseCase == null) {
			throw new IllegalArgumentException("The revoke session use case cannot be null");
		}
		this.sessionRepository = sessionRepository;
		this.revokeSessionUseCase = revokeSessionUseCase;
	}

	@Override
	public SessionResult findOne(SessionCommand command) {
		if (command == null) {
			throw new IllegalArgumentException("The command cannot be null");
		}

		Session session = sessionRepository.findByCode(command.sessionCode())
			.orElseThrow(() -> new SessionNotFoundException(
				"No se encontró la sesión con código " + command.sessionCode()
			));

		return new SessionResult(
			new SessionResult.SessionSummary(
				session.getSessionCode(),
				session.getStatus(),
				session.getAuthenticationType(),
				session.getCreatedAt(),
				session.getExpiresAt(),
				session.getRevokedAt()
			)
		);
	}

	@Override
	public SessionResult revoke(SessionRevokeCommand command) {
		if (command == null) {
			throw new IllegalArgumentException("The command cannot be null");
		}

		Session session = sessionRepository.findByCode(command.sessionCode())
			.orElseThrow(() -> new SessionNotFoundException(
				"No se encontró la sesión con código " + command.sessionCode()
			));

		RevokeSessionResult domainResult = revokeSessionUseCase.execute(
			new RevokeSessionCommand(command.sessionCode(), command.refreshToken())
		);

		return new SessionResult(
			new SessionResult.SessionSummary(
				session.getSessionCode(),
				domainResult.status(),
				session.getAuthenticationType(),
				session.getCreatedAt(),
				session.getExpiresAt(),
				domainResult.revokedAt()
			)
		);
	}
}
