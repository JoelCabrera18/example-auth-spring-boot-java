package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.FakeAccessTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.FakeRefreshTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemoryCredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemoryPersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemorySessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensAlreadyBoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.GenerateTokensCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.GenerateTokensUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.GenerateTokensResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.GeneratedRefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.PasswordHash;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshTokenHash;

@DisplayName("GenerateTokensUseCase")
class GenerateTokensUseCaseTest {

	private static final Code SESSION_CODE = Code.of("11111111-1111-1111-1111-111111111111");
	private static final Code PERSON_CODE = Code.of("22222222-2222-2222-2222-222222222222");
	private static final Code CREDENTIAL_CODE = Code.of("33333333-3333-3333-3333-333333333333");
	private static final Long PERSON_ID = 1L;
	private static final Long CREDENTIAL_ID = 2L;
	// Relativas al reloj: la emisión de tokens usa Instant.now() y una ventana
	// fija en el pasado haría fallar la prueba al día siguiente.
	private static final Instant CREATED_AT = Instant.now();
	private static final Instant EXPIRES_AT = CREATED_AT.plus(1, ChronoUnit.HOURS);

	private static Session activeSessionWithoutTokens() {
		return Session.start(
			SESSION_CODE, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL, CREATED_AT, EXPIRES_AT
		);
	}

	private static AccessToken accessToken() {
		return new AccessToken(
			"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjMifQ.signature",
			Code.of("44444444-4444-4444-4444-444444444444"),
			SESSION_CODE,
			Instant.parse("2026-12-13T10:00:00Z"),
			Instant.parse("2026-12-13T10:30:00Z")
		);
	}

	private static GeneratedRefreshToken generatedRefreshToken() {
		return new GeneratedRefreshToken(
			RefreshToken.of("aBcDeFgHiJkLmNoPqRsTuVwXyZ0123456789"),
			RefreshTokenHash.of("hash:refresh-token")
		);
	}

	private static Credential credential() {
		return Credential.reconstitute(
			CREDENTIAL_ID, CREDENTIAL_CODE, PERSON_ID, Email.of("usuario@ejemplo.com"),
			PasswordHash.of("hash:Str0ng!P@ssw0rd"), AuthenticationType.LOCAL, true, null
		);
	}

	private static GenerateTokensUseCase newUseCase(
		SessionRepositorySpy sessionRepository,
		InMemoryPersonRepository personRepository,
		InMemoryCredentialRepository credentialRepository,
		FakeAccessTokenPort accessTokenPort,
		FakeRefreshTokenPort refreshTokenPort
	) {
		return new GenerateTokensUseCaseImpl(
			sessionRepository, personRepository, credentialRepository, accessTokenPort, refreshTokenPort
		);
	}

	@Nested
	@DisplayName("contrato")
	class Contract {

		@Test
		@DisplayName("es una clase concreta que extiende GenerateTokensUseCase")
		void extendsContract() {
			GenerateTokensUseCase useCase = newUseCase(
				new SessionRepositorySpy(), new InMemoryPersonRepository(), new InMemoryCredentialRepository(),
				new FakeAccessTokenPort(), new FakeRefreshTokenPort()
			);
			assertThat(useCase).isInstanceOf(GenerateTokensUseCase.class);
		}
	}

	@Nested
	@DisplayName("execute con sesión ACTIVE sin tokens")
	class ExecuteValid {

		@Test
		@DisplayName("emite access token y refresh token, los vincula en la sesión y los persiste")
		void generatesAndBindsTokens() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			sessionRepository.add(activeSessionWithoutTokens());

			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			personRepository.add(Person.reconstitute(
				PERSON_ID, PERSON_CODE, Name.of("Joel"), Name.of("Cabrera"),
				Email.of("usuario@ejemplo.com"), null, null, "ACTIVE"
			));

			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			credentialRepository.add(credential());

			FakeAccessTokenPort accessTokenPort = new FakeAccessTokenPort();
			accessTokenPort.setIssuedToken(accessToken());

			FakeRefreshTokenPort refreshTokenPort = new FakeRefreshTokenPort();
			refreshTokenPort.setGenerated(generatedRefreshToken());

			GenerateTokensUseCase useCase = newUseCase(
				sessionRepository, personRepository, credentialRepository, accessTokenPort, refreshTokenPort
			);

			GenerateTokensResult result = useCase.execute(new GenerateTokensCommand(SESSION_CODE));

			assertThat(result).isNotNull();
			assertThat(result.accessToken()).isEqualTo(accessToken());
			assertThat(result.refreshToken()).isEqualTo(generatedRefreshToken().token());
			assertThat(result.sessionExpiresAt()).isEqualTo(EXPIRES_AT);

			// La sesión se cargó con bloqueo
			assertThat(sessionRepository.findByCodeForUpdateCalled).isTrue();
			assertThat(sessionRepository.findByCodeForUpdateCode).isEqualTo(SESSION_CODE);

			// La sesión se persiste tras vincular tokens
			assertThat(sessionRepository.updatedSession).isNotNull();
			assertThat(sessionRepository.updatedSession.getRefreshTokenHash()).isEqualTo(generatedRefreshToken().hash());
			assertThat(sessionRepository.updatedSession.getAccessTokenId()).isEqualTo(accessToken().tokenId());

			// El claim sub es el código de la persona y el token no outlive a la sesión
			assertThat(accessTokenPort.lastClaims()).isNotNull();
			assertThat(accessTokenPort.lastClaims().subject()).isEqualTo(PERSON_CODE);
			assertThat(accessTokenPort.lastClaims().expiresAt()).isBeforeOrEqualTo(EXPIRES_AT);
		}
	}

	@Nested
	@DisplayName("execute con errores")
	class ExecuteInvalid {

		@Test
		@DisplayName("lanza SessionNotFoundException cuando la sesión no existe")
		void throwsWhenSessionNotFound() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			FakeAccessTokenPort accessTokenPort = new FakeAccessTokenPort();
			FakeRefreshTokenPort refreshTokenPort = new FakeRefreshTokenPort();

			GenerateTokensUseCase useCase = newUseCase(
				sessionRepository, personRepository, credentialRepository, accessTokenPort, refreshTokenPort
			);

			assertThatThrownBy(() -> useCase.execute(new GenerateTokensCommand(SESSION_CODE)))
				.isInstanceOf(SessionNotFoundException.class);
		}

		@Test
		@DisplayName("lanza SessionNotActiveException cuando la sesión no es ACTIVE")
		void throwsWhenSessionNotActive() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			Session revoked = activeSessionWithoutTokens();
			revoked.revoke(Instant.parse("2026-12-13T12:00:00Z"));
			sessionRepository.add(revoked);

			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			FakeAccessTokenPort accessTokenPort = new FakeAccessTokenPort();
			FakeRefreshTokenPort refreshTokenPort = new FakeRefreshTokenPort();

			GenerateTokensUseCase useCase = newUseCase(
				sessionRepository, personRepository, credentialRepository, accessTokenPort, refreshTokenPort
			);

			assertThatThrownBy(() -> useCase.execute(new GenerateTokensCommand(SESSION_CODE)))
				.isInstanceOf(SessionNotActiveException.class);
		}

		@Test
		@DisplayName("lanza SessionTokensAlreadyBoundException cuando la sesión ya tiene tokens")
		void throwsWhenTokensAlreadyBound() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			Session withTokens = activeSessionWithoutTokens();
			withTokens.bindTokens(accessToken(), RefreshTokenHash.of("hash:existing"));
			sessionRepository.add(withTokens);

			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			FakeAccessTokenPort accessTokenPort = new FakeAccessTokenPort();
			FakeRefreshTokenPort refreshTokenPort = new FakeRefreshTokenPort();

			GenerateTokensUseCase useCase = newUseCase(
				sessionRepository, personRepository, credentialRepository, accessTokenPort, refreshTokenPort
			);

			assertThatThrownBy(() -> useCase.execute(new GenerateTokensCommand(SESSION_CODE)))
				.isInstanceOf(SessionTokensAlreadyBoundException.class);
		}
	}

	/**
	 * Spy de SessionRepository que registra las llamadas a findByCodeForUpdate y update.
	 */
	static class SessionRepositorySpy extends InMemorySessionRepository {

		boolean findByCodeForUpdateCalled;
		Code findByCodeForUpdateCode;
		Session updatedSession;

		@Override
		public Optional<Session> findByCodeForUpdate(Code sessionCode) {
			this.findByCodeForUpdateCalled = true;
			this.findByCodeForUpdateCode = sessionCode;
			return super.findByCodeForUpdate(sessionCode);
		}

		@Override
		public Session update(Session session) {
			this.updatedSession = session;
			return super.update(session);
		}
	}
}
