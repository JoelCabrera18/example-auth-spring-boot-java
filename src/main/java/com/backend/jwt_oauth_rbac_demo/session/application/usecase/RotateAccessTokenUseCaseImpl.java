package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import java.time.Duration;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.AccessTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.PersonRepository;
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
 * El claim {@code sub} es el código de la persona, igual que en la emisión
 * inicial, para que el filtro de autenticación resuelva siempre al mismo
 * principal.
 */
@Service
public class RotateAccessTokenUseCaseImpl extends RotateAccessTokenUseCase {

	private static final long ACCESS_TOKEN_TTL_SECONDS = 900;

	private final SessionRepository sessionRepository;
	private final PersonRepository personRepository;
	private final AccessTokenPort accessTokenPort;

	public RotateAccessTokenUseCaseImpl(
		SessionRepository sessionRepository,
		PersonRepository personRepository,
		AccessTokenPort accessTokenPort
	) {
		if (sessionRepository == null) {
			throw new IllegalArgumentException("The session repository cannot be null");
		}
		if (personRepository == null) {
			throw new IllegalArgumentException("The person repository cannot be null");
		}
		if (accessTokenPort == null) {
			throw new IllegalArgumentException("The access token port cannot be null");
		}
		this.sessionRepository = sessionRepository;
		this.personRepository = personRepository;
		this.accessTokenPort = accessTokenPort;
	}

	@Override
	@Transactional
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

		Person person = personRepository.findById(session.getPersonId())
			.orElseThrow(() -> new PersonNotFoundException(
				"No se encontró la persona asociada a la sesión " + command.sessionCode()
			));

		Instant now = Instant.now();
		Code tokenId = Code.generate();

		AccessTokenClaims claims = new AccessTokenClaims(
			person.getPersonCode(),
			session.getSessionCode(),
			tokenId,
			session.getAuthenticationType(),
			now,
			session.accessTokenExpiresAt(now, Duration.ofSeconds(ACCESS_TOKEN_TTL_SECONDS))
		);

		AccessToken newAccessToken = accessTokenPort.issue(claims);

		session.rotateAccessToken(newAccessToken);
		sessionRepository.update(session);

		return new RotateAccessTokenResult(newAccessToken);
	}
}
