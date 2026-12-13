package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.FakeHashPort;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemorySessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import java.util.Optional;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidRefreshTokenException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.RevokeSessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.RevokeSessionUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.RevokeSessionResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;
import java.util.Optional;

@DisplayName("RevokeSessionUseCase")
class RevokeSessionUseCaseTest {

	private static final Code SESSION_CODE = Code.of("11111111-1111-1111-1111-111111111111");
	private static final Long PERSON_ID = 1L;
	private static final Long CREDENTIAL_ID = 2L;
	private static final Instant CREATED_AT = Instant.parse("2026-12-13T10:00:00Z");
	private static final Instant EXPIRES_AT = Instant.parse("2026-12-13T23:00:00Z");
	private static final String VALID_REFRESH_TOKEN = "aBcDeFgHiJkLmNoPqRsTuVwXyZ0123456789";
	private static final Instant REVOKED_AT = Instant.parse("2026-12-13T12:00:00Z");

	private static Session activeSessionWithTokens() {
		Session session = Session.start(
			SESSION_CODE, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL, CREATED_AT, EXPIRES_AT
		);
		session.bindTokens(
			new com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken(
				"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjMifQ.signature",
				Code.of("44444444-4444-4444-4444-444444444444"),
				SESSION_CODE,
				Instant.parse("2026-12-13T10:00:00Z"),
				Instant.parse("2026-12-13T10:30:00Z")
			),
			com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshTokenHash.of("hash:" + VALID_REFRESH_TOKEN)
		);
		return session;
	}

	private static RevokeSessionUseCase newUseCase(
		SessionRepositorySpy sessionRepository,
		FakeHashPort hashPort
	) {
		return new RevokeSessionUseCaseImpl(sessionRepository, hashPort);
	}

	@Nested
	@DisplayName("contrato")
	class Contract {

		@Test
		@DisplayName("es una clase concreta que extiende RevokeSessionUseCase")
		void extendsContract() {
			RevokeSessionUseCase useCase = newUseCase(new SessionRepositorySpy(), new FakeHashPort());
			assertThat(useCase).isInstanceOf(RevokeSessionUseCase.class);
		}
	}

	@Nested
	@DisplayName("execute con sesión ACTIVE y refresh token válido")
	class ExecuteValid {

		@Test
		@DisplayName("revoca la sesión, la persiste y devuelve el resultado")
		void revokesActiveSessionAndPersists() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			sessionRepository.add(activeSessionWithTokens());

			FakeHashPort hashPort = new FakeHashPort();
			hashPort.setMatchResult(true);

			RevokeSessionUseCase useCase = newUseCase(sessionRepository, hashPort);

			RevokeSessionResult result = useCase.execute(
				new RevokeSessionCommand(SESSION_CODE, new RefreshToken(VALID_REFRESH_TOKEN))
			);

			assertThat(result).isNotNull();
			assertThat(result.sessionCode()).isEqualTo(SESSION_CODE);
			assertThat(result.status()).isEqualTo(SessionStatus.REVOKED);
			assertThat(result.revokedAt()).isNotNull();

			// La sesión se cargó con bloqueo
			assertThat(sessionRepository.findByCodeForUpdateCalled).isTrue();
			assertThat(sessionRepository.findByCodeForUpdateCode).isEqualTo(SESSION_CODE);

			// La sesión se persiste revocada
			assertThat(sessionRepository.updatedSession).isNotNull();
			assertThat(sessionRepository.updatedSession.getStatus()).isEqualTo(SessionStatus.REVOKED);
			assertThat(sessionRepository.updatedSession.getRevokedAt()).isEqualTo(result.revokedAt());

			// El hash port recibió el refresh token y el hash almacenado
			assertThat(hashPort.lastPlainText()).isEqualTo(VALID_REFRESH_TOKEN);
			assertThat(hashPort.lastHash()).isEqualTo("hash:" + VALID_REFRESH_TOKEN);
		}
	}

	@Nested
	@DisplayName("execute con errores")
	class ExecuteInvalid {

		@Test
		@DisplayName("lanza SessionNotFoundException cuando la sesión no existe")
		void throwsWhenSessionNotFound() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			FakeHashPort hashPort = new FakeHashPort();
			hashPort.setMatchResult(true);

			RevokeSessionUseCase useCase = newUseCase(sessionRepository, hashPort);

			assertThatThrownBy(() -> useCase.execute(
				new RevokeSessionCommand(SESSION_CODE, new RefreshToken(VALID_REFRESH_TOKEN))
			)).isInstanceOf(SessionNotFoundException.class);
		}

		@Test
		@DisplayName("lanza SessionNotActiveException cuando la sesión no es ACTIVE")
		void throwsWhenSessionNotActive() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			Session revoked = activeSessionWithTokens();
			revoked.revoke(Instant.parse("2026-12-13T11:30:00Z"));
			sessionRepository.add(revoked);

			FakeHashPort hashPort = new FakeHashPort();
			hashPort.setMatchResult(true);

			RevokeSessionUseCase useCase = newUseCase(sessionRepository, hashPort);

			assertThatThrownBy(() -> useCase.execute(
				new RevokeSessionCommand(SESSION_CODE, new RefreshToken(VALID_REFRESH_TOKEN))
			)).isInstanceOf(SessionNotActiveException.class);
		}

		@Test
		@DisplayName("lanza InvalidRefreshTokenException cuando el refresh token no coincide")
		void throwsWhenRefreshTokenDoesNotMatch() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			sessionRepository.add(activeSessionWithTokens());

			FakeHashPort hashPort = new FakeHashPort();
			hashPort.setMatchResult(false);

			RevokeSessionUseCase useCase = newUseCase(sessionRepository, hashPort);

			assertThatThrownBy(() -> useCase.execute(
				new RevokeSessionCommand(SESSION_CODE, new RefreshToken(VALID_REFRESH_TOKEN))
			)).isInstanceOf(InvalidRefreshTokenException.class);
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
