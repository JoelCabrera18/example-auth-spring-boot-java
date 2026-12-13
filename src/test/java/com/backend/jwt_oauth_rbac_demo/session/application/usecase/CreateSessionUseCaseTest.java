package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemoryCredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemoryPersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemorySessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialPersonMismatchException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.CreateSessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.CreateSessionUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.CreateSessionResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.PasswordHash;

@DisplayName("CreateSessionUseCase")
class CreateSessionUseCaseTest {

	private static final Code PERSON_CODE = Code.of("11111111-1111-1111-1111-111111111111");
	private static final Code CREDENTIAL_CODE = Code.of("22222222-2222-2222-2222-222222222222");
	private static final Long PERSON_ID = 1L;
	private static final Long CREDENTIAL_ID = 2L;
	private static final Email EMAIL = Email.of("usuario@ejemplo.com");

	private static Person person() {
		return Person.reconstitute(
			PERSON_ID, PERSON_CODE, Name.of("Joel"), Name.of("Cabrera"), EMAIL,
			null, null, "ACTIVE"
		);
	}

	private static Credential credentialRelatedToPerson() {
		return Credential.reconstitute(
			CREDENTIAL_ID, CREDENTIAL_CODE, PERSON_ID, EMAIL,
			PasswordHash.of("hash:Str0ng!P@ssw0rd"), AuthenticationType.LOCAL, true, null
		);
	}

	private static Credential credentialOfAnotherPerson() {
		return Credential.reconstitute(
			99L, CREDENTIAL_CODE, 99L, EMAIL,
			PasswordHash.of("hash:Str0ng!P@ssw0rd"), AuthenticationType.LOCAL, true, null
		);
	}

	private static CreateSessionUseCase newUseCase(
		SessionRepositoryStub sessionRepository,
		InMemoryPersonRepository personRepository,
		InMemoryCredentialRepository credentialRepository
	) {
		return new CreateSessionUseCaseImpl(sessionRepository, personRepository, credentialRepository);
	}

	@Nested
	@DisplayName("contrato")
	class Contract {

		@Test
		@DisplayName("es una clase concreta que extiende CreateSessionUseCase")
		void extendsContract() {
			CreateSessionUseCase useCase = newUseCase(
				new SessionRepositoryStub(), new InMemoryPersonRepository(), new InMemoryCredentialRepository()
			);
			assertThat(useCase).isInstanceOf(CreateSessionUseCase.class);
		}
	}

	@Nested
	@DisplayName("execute con persona y credencial válidas")
	class ExecuteValid {

		@Test
		@DisplayName("crea una sesión ACTIVE, la persiste y la devuelve")
		void createsActiveSessionAndPersists() {
			SessionRepositoryStub sessionRepository = new SessionRepositoryStub();
			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			personRepository.add(person());

			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			credentialRepository.add(credentialRelatedToPerson());

			CreateSessionUseCase useCase = newUseCase(sessionRepository, personRepository, credentialRepository);

			CreateSessionResult result = useCase.execute(
				new CreateSessionCommand(PERSON_CODE, CREDENTIAL_CODE)
			);

			assertThat(result).isNotNull();
			assertThat(result.session()).isNotNull();
			assertThat(result.session().getStatus()).isEqualTo(SessionStatus.ACTIVE);
			assertThat(result.session().getPersonId()).isEqualTo(PERSON_ID);
			assertThat(result.session().getCredentialId()).isEqualTo(CREDENTIAL_ID);
			assertThat(result.session().getSessionCode()).isNotNull();
			assertThat(result.session().getCreatedAt()).isNotNull();
			assertThat(result.session().getExpiresAt()).isNotNull();
			assertThat(result.session().getExpiresAt()).isAfter(result.session().getCreatedAt());
			assertThat(sessionRepository.createdSession).isEqualTo(result.session());
		}
	}

	@Nested
	@DisplayName("execute con errores")
	class ExecuteInvalid {

		@Test
		@DisplayName("lanza PersonNotFoundException cuando la persona no existe")
		void throwsWhenPersonNotFound() {
			SessionRepositoryStub sessionRepository = new SessionRepositoryStub();
			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			credentialRepository.add(credentialRelatedToPerson());

			CreateSessionUseCase useCase = newUseCase(sessionRepository, personRepository, credentialRepository);

			assertThatThrownBy(() -> useCase.execute(new CreateSessionCommand(PERSON_CODE, CREDENTIAL_CODE)))
				.isInstanceOf(PersonNotFoundException.class);
		}

		@Test
		@DisplayName("lanza CredentialNotFoundException cuando la credencial no existe")
		void throwsWhenCredentialNotFound() {
			SessionRepositoryStub sessionRepository = new SessionRepositoryStub();
			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			personRepository.add(person());
			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();

			CreateSessionUseCase useCase = newUseCase(sessionRepository, personRepository, credentialRepository);

			assertThatThrownBy(() -> useCase.execute(new CreateSessionCommand(PERSON_CODE, CREDENTIAL_CODE)))
				.isInstanceOf(CredentialNotFoundException.class);
		}

		@Test
		@DisplayName("lanza CredentialPersonMismatchException cuando la credencial no pertenece a la persona")
		void throwsWhenCredentialDoesNotBelongToPerson() {
			SessionRepositoryStub sessionRepository = new SessionRepositoryStub();
			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			personRepository.add(person());

			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			credentialRepository.add(credentialOfAnotherPerson());

			CreateSessionUseCase useCase = newUseCase(sessionRepository, personRepository, credentialRepository);

			assertThatThrownBy(() -> useCase.execute(new CreateSessionCommand(PERSON_CODE, CREDENTIAL_CODE)))
				.isInstanceOf(CredentialPersonMismatchException.class);
		}
	}

	/**
	 * Stub de SessionRepository que registra la sesión creada para assertions.
	 */
	static class SessionRepositoryStub extends InMemorySessionRepository {

		Session createdSession;

		@Override
		public Session create(Session session) {
			this.createdSession = session;
			return super.create(session);
		}
	}
}
