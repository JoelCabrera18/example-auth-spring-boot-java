package com.backend.jwt_oauth_rbac_demo.session.application.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemoryPersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemorySessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidRefreshTokenException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionAccessDeniedException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.RevokeSessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.RevokeSessionUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.RevokeSessionResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshTokenHash;

@DisplayName("SessionService")
class SessionServiceTest {

	private static final Code SESSION_CODE = Code.of("11111111-1111-1111-1111-111111111111");
	private static final Code PERSON_CODE = Code.of("77777777-7777-4777-8777-777777777777");
	private static final Code OTHER_PERSON_CODE = Code.of("88888888-8888-4888-8888-888888888888");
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
			RefreshTokenHash.of("hash:" + VALID_REFRESH_TOKEN)
		);
		return session;
	}

	private static Session revokedSession() {
		Session session = activeSessionWithTokens();
		session.revoke(REVOKED_AT);
		return session;
	}

	private static SessionService newService(
		SessionRepositorySpy sessionRepository,
		RevokeSessionUseCaseStub revokeSessionUseCase
	) {
		return newService(sessionRepository, ownerPersonRepository(), revokeSessionUseCase);
	}

	private static SessionService newService(
		SessionRepositorySpy sessionRepository,
		InMemoryPersonRepository personRepository,
		RevokeSessionUseCaseStub revokeSessionUseCase
	) {
		return new SessionServiceImpl(sessionRepository, personRepository, revokeSessionUseCase);
	}

	private static InMemoryPersonRepository ownerPersonRepository() {
		InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
		personRepository.add(Person.reconstitute(
			PERSON_ID, PERSON_CODE, Name.of("Joel"), Name.of("Cabrera"),
			Email.of("usuario@ejemplo.com"), null, null, "ACTIVE"
		));
		return personRepository;
	}

	@Nested
	@DisplayName("contrato")
	class Contract {

		@Test
		@DisplayName("es una clase concreta que extiende SessionService")
		void extendsContract() {
			SessionService service = newService(
				new SessionRepositorySpy(), new RevokeSessionUseCaseStub()
			);
			assertThat(service).isInstanceOf(SessionService.class);
		}
	}

	@Nested
	@DisplayName("findOne con sesión existente")
	class FindOneValid {

		@Test
		@DisplayName("devuelve el resumen de la sesión sin secretos")
		void returnsSessionSummary() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			sessionRepository.add(activeSessionWithTokens());

			RevokeSessionUseCaseStub revokeSessionUseCase = new RevokeSessionUseCaseStub();

			SessionService service = newService(sessionRepository, revokeSessionUseCase);

			SessionResult result = service.findOne(new SessionCommand(SESSION_CODE, PERSON_CODE));

			assertThat(result).isNotNull();
			assertThat(result.session()).isNotNull();
			assertThat(result.session().sessionCode()).isEqualTo(SESSION_CODE.value());
			assertThat(result.session().status()).isEqualTo(SessionStatus.ACTIVE);
			assertThat(result.session().authenticationType()).isEqualTo(AuthenticationType.LOCAL);
			assertThat(result.session().createdAt()).isEqualTo(CREATED_AT);
			assertThat(result.session().expiresAt()).isEqualTo(EXPIRES_AT);
			assertThat(result.session().revokedAt()).isNull();
		}
	}

	@Nested
	@DisplayName("findOne con errores")
	class FindOneInvalid {

		@Test
		@DisplayName("lanza SessionNotFoundException cuando la sesión no existe")
		void throwsWhenSessionNotFound() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			RevokeSessionUseCaseStub revokeSessionUseCase = new RevokeSessionUseCaseStub();

			SessionService service = newService(sessionRepository, revokeSessionUseCase);

			assertThatThrownBy(() -> service.findOne(new SessionCommand(SESSION_CODE, PERSON_CODE)))
				.isInstanceOf(SessionNotFoundException.class);
		}

		@Test
		@DisplayName("lanza SessionAccessDeniedException cuando el solicitante no es el dueño")
		void throwsWhenRequesterIsNotOwner() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			sessionRepository.add(activeSessionWithTokens());

			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			personRepository.add(Person.reconstitute(
				PERSON_ID + 1, OTHER_PERSON_CODE, Name.of("Otra"), Name.of("Persona"),
				Email.of("otra@ejemplo.com"), null, null, "ACTIVE"
			));

			SessionService service = newService(sessionRepository, personRepository, new RevokeSessionUseCaseStub());

			assertThatThrownBy(() -> service.findOne(new SessionCommand(SESSION_CODE, OTHER_PERSON_CODE)))
				.isInstanceOf(SessionAccessDeniedException.class);
		}
	}

	@Nested
	@DisplayName("revoke con sesión ACTIVE y refresh token válido")
	class RevokeValid {

		@Test
		@DisplayName("delega en RevokeSessionUseCase y devuelve el resumen REVOKED")
		void revokesActiveSessionAndPersists() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			sessionRepository.add(activeSessionWithTokens());

			RevokeSessionUseCaseStub revokeSessionUseCase = new RevokeSessionUseCaseStub();
			revokeSessionUseCase.setResult(
				new RevokeSessionResult(SESSION_CODE, SessionStatus.REVOKED, REVOKED_AT)
			);

			SessionService service = newService(sessionRepository, revokeSessionUseCase);

			SessionResult result = service.revoke(
				new SessionRevokeCommand(SESSION_CODE, new RefreshToken(VALID_REFRESH_TOKEN))
			);

			assertThat(result).isNotNull();
			assertThat(result.session()).isNotNull();
			assertThat(result.session().sessionCode()).isEqualTo(SESSION_CODE.value());
			assertThat(result.session().status()).isEqualTo(SessionStatus.REVOKED);
			assertThat(result.session().revokedAt()).isEqualTo(REVOKED_AT);

			// RevokeSessionUseCase recibió el comando correcto
			assertThat(revokeSessionUseCase.lastCommand).isNotNull();
			assertThat(revokeSessionUseCase.lastCommand.sessionCode()).isEqualTo(SESSION_CODE);
			assertThat(revokeSessionUseCase.lastCommand.refreshToken().value())
				.isEqualTo(VALID_REFRESH_TOKEN);

			// El servicio recargó la sesión desde el repositorio después de revocar
			assertThat(sessionRepository.findByCodeCalled).isTrue();
			assertThat(sessionRepository.findByCodeCode).isEqualTo(SESSION_CODE);
		}
	}

	@Nested
	@DisplayName("revoke con errores")
	class RevokeInvalid {

		@Test
		@DisplayName("propaga SessionNotFoundException de RevokeSessionUseCase")
		void throwsWhenSessionNotFound() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			RevokeSessionUseCaseStub revokeSessionUseCase = new RevokeSessionUseCaseStub();
			revokeSessionUseCase.setException(new SessionNotFoundException("no existe"));

			SessionService service = newService(sessionRepository, revokeSessionUseCase);

			assertThatThrownBy(() -> service.revoke(
				new SessionRevokeCommand(SESSION_CODE, new RefreshToken(VALID_REFRESH_TOKEN))
			)).isInstanceOf(SessionNotFoundException.class);
		}

		@Test
		@DisplayName("propaga SessionNotActiveException de RevokeSessionUseCase")
		void throwsWhenSessionNotActive() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			sessionRepository.add(activeSessionWithTokens());
			RevokeSessionUseCaseStub revokeSessionUseCase = new RevokeSessionUseCaseStub();
			revokeSessionUseCase.setException(new SessionNotActiveException("no activa"));

			SessionService service = newService(sessionRepository, revokeSessionUseCase);

			assertThatThrownBy(() -> service.revoke(
				new SessionRevokeCommand(SESSION_CODE, new RefreshToken(VALID_REFRESH_TOKEN))
			)).isInstanceOf(SessionNotActiveException.class);
		}

		@Test
		@DisplayName("propaga InvalidRefreshTokenException de RevokeSessionUseCase")
		void throwsWhenRefreshTokenDoesNotMatch() {
			SessionRepositorySpy sessionRepository = new SessionRepositorySpy();
			sessionRepository.add(activeSessionWithTokens());
			RevokeSessionUseCaseStub revokeSessionUseCase = new RevokeSessionUseCaseStub();
			revokeSessionUseCase.setException(new InvalidRefreshTokenException("token invalido"));

			SessionService service = newService(sessionRepository, revokeSessionUseCase);

			assertThatThrownBy(() -> service.revoke(
				new SessionRevokeCommand(SESSION_CODE, new RefreshToken(VALID_REFRESH_TOKEN))
			)).isInstanceOf(InvalidRefreshTokenException.class);
		}
	}

	/**
	 * Spy de SessionRepository que registra las llamadas a findByCode.
	 */
	static class SessionRepositorySpy extends InMemorySessionRepository {

		boolean findByCodeCalled;
		Code findByCodeCode;

		@Override
		public Optional<Session> findByCode(Code sessionCode) {
			this.findByCodeCalled = true;
			this.findByCodeCode = sessionCode;
			return super.findByCode(sessionCode);
		}
	}

	/**
	 * Stub de RevokeSessionUseCase para pruebas de unidad.
	 */
	static class RevokeSessionUseCaseStub extends RevokeSessionUseCase {

		RevokeSessionCommand lastCommand;
		RevokeSessionResult result;
		RuntimeException exception;

		public void setResult(RevokeSessionResult result) {
			this.result = result;
		}

		public void setException(RuntimeException exception) {
			this.exception = exception;
		}

		@Override
		public RevokeSessionResult execute(RevokeSessionCommand command) {
			this.lastCommand = command;
			if (exception != null) {
				throw exception;
			}
			return result;
		}
	}
}
