package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.FakeAccessTokenPort;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemoryPersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemorySessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.RotateAccessTokenCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.RotateAccessTokenUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.RotateAccessTokenResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshTokenHash;

@DisplayName("RotateAccessTokenUseCase")
class RotateAccessTokenUseCaseTest {

	private static final Code SESSION_CODE = Code.of("11111111-1111-1111-1111-111111111111");
	private static final Code PERSON_CODE = Code.of("77777777-7777-4777-8777-777777777777");
	private static final Long PERSON_ID = 1L;
	private static final Long CREDENTIAL_ID = 2L;
	// Relativas al reloj: la emisión de tokens usa Instant.now() y una ventana
	// fija en el pasado haría fallar la prueba al día siguiente.
	private static final Instant CREATED_AT = Instant.now();
	private static final Instant EXPIRES_AT = CREATED_AT.plus(1, ChronoUnit.HOURS);

	private static Session activeSessionWithTokens() {
		Session session = Session.start(
			SESSION_CODE, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL, CREATED_AT, EXPIRES_AT
		);
		session.bindTokens(
			new AccessToken(
				"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjMifQ.signature",
				Code.of("44444444-4444-4444-4444-444444444444"),
				SESSION_CODE,
				Instant.parse("2026-12-13T10:00:00Z"),
				Instant.parse("2026-12-13T10:30:00Z")
			),
			RefreshTokenHash.of("hash:refresh-token")
		);
		return session;
	}

	private static RotateAccessTokenUseCase newUseCase(
		InMemorySessionRepository sessionRepository,
		FakeAccessTokenPort accessTokenPort
	) {
		InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
		personRepository.add(Person.reconstitute(
			PERSON_ID, PERSON_CODE, Name.of("Joel"), Name.of("Cabrera"),
			Email.of("usuario@ejemplo.com"), null, null, "ACTIVE"
		));
		return new RotateAccessTokenUseCaseImpl(sessionRepository, personRepository, accessTokenPort);
	}

	@Nested
	@DisplayName("contrato")
	class Contract {

		@Test
		@DisplayName("es una clase concreta que extiende RotateAccessTokenUseCase")
		void extendsContract() {
			RotateAccessTokenUseCase useCase = newUseCase(
				new InMemorySessionRepository(), new FakeAccessTokenPort()
			);
			assertThat(useCase).isInstanceOf(RotateAccessTokenUseCase.class);
		}
	}

	@Nested
	@DisplayName("execute con sesión ACTIVE y tokens vinculados")
	class ExecuteValid {

		@Test
		@DisplayName("rota el access token vigente y devuelve el nuevo")
		void rotatesAccessTokenAndReturnsNewOne() {
			InMemorySessionRepository sessionRepository = new InMemorySessionRepository();
			sessionRepository.add(activeSessionWithTokens());

			FakeAccessTokenPort accessTokenPort = new FakeAccessTokenPort();
			AccessToken newAccessToken = new AccessToken(
				"nuevo-valor-jwt",
				Code.of("55555555-5555-5555-5555-555555555555"),
				SESSION_CODE,
				Instant.parse("2026-12-13T10:15:00Z"),
				Instant.parse("2026-12-13T10:45:00Z")
			);
			accessTokenPort.setIssuedToken(newAccessToken);

			RotateAccessTokenUseCase useCase = newUseCase(sessionRepository, accessTokenPort);

			RotateAccessTokenResult result = useCase.execute(
				new RotateAccessTokenCommand(SESSION_CODE)
			);

			assertThat(result).isNotNull();
			assertThat(result.accessToken()).isEqualTo(newAccessToken);

			// La sesión se persiste con el nuevo token vinculado
			Session updatedSession = sessionRepository.findByCode(SESSION_CODE)
				.orElseThrow(() -> new AssertionError("Sesión no encontrada tras rotación"));
			assertThat(updatedSession.getAccessTokenId()).isEqualTo(newAccessToken.tokenId());
			assertThat(updatedSession.getAccessTokenIssuedAt()).isEqualTo(newAccessToken.issuedAt());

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
			InMemorySessionRepository sessionRepository = new InMemorySessionRepository();
			FakeAccessTokenPort accessTokenPort = new FakeAccessTokenPort();

			RotateAccessTokenUseCase useCase = newUseCase(sessionRepository, accessTokenPort);

			assertThatThrownBy(() -> useCase.execute(
				new RotateAccessTokenCommand(SESSION_CODE)
			)).isInstanceOf(SessionNotFoundException.class);
		}

		@Test
		@DisplayName("lanza SessionNotActiveException cuando la sesión no es ACTIVE")
		void throwsWhenSessionNotActive() {
			InMemorySessionRepository sessionRepository = new InMemorySessionRepository();
			Session revoked = activeSessionWithTokens();
			revoked.revoke(Instant.parse("2026-12-13T12:00:00Z"));
			sessionRepository.add(revoked);

			FakeAccessTokenPort accessTokenPort = new FakeAccessTokenPort();

			RotateAccessTokenUseCase useCase = newUseCase(sessionRepository, accessTokenPort);

			assertThatThrownBy(() -> useCase.execute(
				new RotateAccessTokenCommand(SESSION_CODE)
			)).isInstanceOf(SessionNotActiveException.class);
		}

		@Test
		@DisplayName("lanza SessionTokensRequiredException cuando no hay tokens vinculados")
		void throwsWhenTokensNotBound() {
			InMemorySessionRepository sessionRepository = new InMemorySessionRepository();
			Session sessionWithoutTokens = Session.start(
				SESSION_CODE, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL, CREATED_AT, EXPIRES_AT
			);
			sessionRepository.add(sessionWithoutTokens);

			FakeAccessTokenPort accessTokenPort = new FakeAccessTokenPort();

			RotateAccessTokenUseCase useCase = newUseCase(sessionRepository, accessTokenPort);

			assertThatThrownBy(() -> useCase.execute(
				new RotateAccessTokenCommand(SESSION_CODE)
			)).isInstanceOf(SessionTokensRequiredException.class);
		}
	}
}
