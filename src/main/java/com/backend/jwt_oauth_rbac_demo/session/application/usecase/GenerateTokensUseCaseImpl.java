package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import java.time.Duration;
import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensAlreadyBoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.AccessTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.RefreshTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.CredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.PersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.SessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.GenerateTokensCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.GenerateTokensUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.GenerateTokensResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessTokenClaims;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.GeneratedRefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshTokenHash;

/**
 * Implementación del caso de uso de generación de tokens.
 *
 * Para una sesión ACTIVE emite el token de acceso firmado por el backend y un
 * refresh token opaco. Solo el hash del refresh token se persiste en la
 * sesión; el valor en texto plano se devuelve una única vez.
 */
@Service
public class GenerateTokensUseCaseImpl extends GenerateTokensUseCase {

	private static final long ACCESS_TOKEN_TTL_SECONDS = 900;

	private final SessionRepository sessionRepository;
	private final PersonRepository personRepository;
	private final CredentialRepository credentialRepository;
	private final AccessTokenPort accessTokenPort;
	private final RefreshTokenPort refreshTokenPort;

	public GenerateTokensUseCaseImpl(
		SessionRepository sessionRepository,
		PersonRepository personRepository,
		CredentialRepository credentialRepository,
		AccessTokenPort accessTokenPort,
		RefreshTokenPort refreshTokenPort
	) {
		if (sessionRepository == null) {
			throw new IllegalArgumentException("The session repository cannot be null");
		}
		if (personRepository == null) {
			throw new IllegalArgumentException("The person repository cannot be null");
		}
		if (credentialRepository == null) {
			throw new IllegalArgumentException("The credential repository cannot be null");
		}
		if (accessTokenPort == null) {
			throw new IllegalArgumentException("The access token port cannot be null");
		}
		if (refreshTokenPort == null) {
			throw new IllegalArgumentException("The refresh token port cannot be null");
		}
		this.sessionRepository = sessionRepository;
		this.personRepository = personRepository;
		this.credentialRepository = credentialRepository;
		this.accessTokenPort = accessTokenPort;
		this.refreshTokenPort = refreshTokenPort;
	}

	@Override
	@Transactional
	public GenerateTokensResult execute(GenerateTokensCommand command) {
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

		if (session.getRefreshTokenHash() != null) {
			throw new SessionTokensAlreadyBoundException(
				"La sesión ya tiene tokens vinculados; use rotateAccessToken o rotateRefreshToken"
			);
		}

		Person person = personRepository.findById(session.getPersonId())
			.orElseThrow(() -> new PersonNotFoundException(
				"No se encontró la persona asociada a la sesión " + command.sessionCode()
			));

		Credential credential = credentialRepository.findById(session.getCredentialId())
			.orElseThrow(() -> new CredentialNotFoundException(
				"No se encontró la credencial asociada a la sesión " + command.sessionCode()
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

		AccessToken accessToken = accessTokenPort.issue(claims);
		GeneratedRefreshToken generated = refreshTokenPort.generate();

		session.bindTokens(accessToken, generated.hash());
		sessionRepository.update(session);

		return new GenerateTokensResult(
			accessToken,
			generated.token(),
			session.getExpiresAt()
		);
	}
}
