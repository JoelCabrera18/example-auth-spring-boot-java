package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.FakeHashPort;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemoryCredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.application.usecase.fakes.InMemoryPersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidCredentialsException;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.AuthenticateUserCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.AuthenticateUserUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.AuthenticateUserResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Password;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.PasswordHash;

@DisplayName("AuthenticateUserUseCase")
class AuthenticateUserUseCaseTest {

	private static final Code PERSON_CODE = Code.of("11111111-1111-1111-1111-111111111111");
	private static final Code CREDENTIAL_CODE = Code.of("22222222-2222-2222-2222-222222222222");
	private static final Long PERSON_ID = 1L;
	private static final Long CREDENTIAL_ID = 2L;
	private static final Email EMAIL = Email.of("usuario@ejemplo.com");
	private static final Password PASSWORD = Password.of("Str0ng!P@ssw0rd");

	private static Person person() {
		return Person.reconstitute(
			PERSON_ID, PERSON_CODE, Name.of("Joel"), Name.of("Cabrera"), EMAIL,
			null, null, "ACTIVE"
		);
	}

	private static Credential credential(String hashValue, boolean enabled, AuthenticationType authType) {
		return Credential.reconstitute(
			CREDENTIAL_ID, CREDENTIAL_CODE, PERSON_ID, EMAIL,
			PasswordHash.of(hashValue), authType, enabled, null
		);
	}

	private static AuthenticateUserUseCase newUseCase(
		InMemoryCredentialRepository credentialRepository,
		InMemoryPersonRepository personRepository,
		FakeHashPort hashPort
	) {
		return new AuthenticateUserUseCaseImpl(credentialRepository, personRepository, hashPort);
	}

	@Nested
	@DisplayName("contrato")
	class Contract {

		@Test
		@DisplayName("es una clase concreta que extiende AuthenticateUserUseCase")
		void extendsContract() {
			AuthenticateUserUseCase useCase = newUseCase(
				new InMemoryCredentialRepository(), new InMemoryPersonRepository(), new FakeHashPort()
			);
			assertThat(useCase).isInstanceOf(AuthenticateUserUseCase.class);
		}
	}

	@Nested
	@DisplayName("execute con credenciales válidas")
	class ExecuteValid {

		@Test
		@DisplayName("devuelve la persona y la credencial autenticadas")
		void returnsPersonAndCredential() {
			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			credentialRepository.add(credential("hash:Str0ng!P@ssw0rd", true, AuthenticationType.LOCAL));

			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			personRepository.add(person());

			FakeHashPort hashPort = new FakeHashPort();
			hashPort.setMatchResult(true);

			AuthenticateUserUseCase useCase = newUseCase(credentialRepository, personRepository, hashPort);

			AuthenticateUserResult result = useCase.execute(new AuthenticateUserCommand(EMAIL, PASSWORD));

			assertThat(result).isNotNull();
			assertThat(result.person()).isEqualTo(person());
			assertThat(result.credential()).isEqualTo(credential("hash:Str0ng!P@ssw0rd", true, AuthenticationType.LOCAL));
			assertThat(hashPort.lastPlainText()).isEqualTo(PASSWORD.value());
			assertThat(hashPort.lastHash()).isEqualTo("hash:Str0ng!P@ssw0rd");
		}
	}

	@Nested
	@DisplayName("execute con credenciales inválidas")
	class ExecuteInvalid {

		@Test
		@DisplayName("lanza InvalidCredentialsException cuando el correo no existe")
		void throwsWhenEmailNotFound() {
			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			FakeHashPort hashPort = new FakeHashPort();

			AuthenticateUserUseCase useCase = newUseCase(credentialRepository, personRepository, hashPort);

			assertThatThrownBy(() -> useCase.execute(new AuthenticateUserCommand(EMAIL, PASSWORD)))
				.isInstanceOf(InvalidCredentialsException.class);
		}

		@Test
		@DisplayName("lanza InvalidCredentialsException cuando la contraseña no coincide")
		void throwsWhenPasswordDoesNotMatch() {
			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			credentialRepository.add(credential("hash:otra-contrasena", true, AuthenticationType.LOCAL));

			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			personRepository.add(person());

			FakeHashPort hashPort = new FakeHashPort();
			hashPort.setMatchResult(false);

			AuthenticateUserUseCase useCase = newUseCase(credentialRepository, personRepository, hashPort);

			assertThatThrownBy(() -> useCase.execute(new AuthenticateUserCommand(EMAIL, PASSWORD)))
				.isInstanceOf(InvalidCredentialsException.class);
		}

		@Test
		@DisplayName("lanza InvalidCredentialsException cuando la credencial está deshabilitada")
		void throwsWhenCredentialDisabled() {
			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			credentialRepository.add(credential("hash:Str0ng!P@ssw0rd", false, AuthenticationType.LOCAL));

			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			personRepository.add(person());

			FakeHashPort hashPort = new FakeHashPort();
			hashPort.setMatchResult(true);

			AuthenticateUserUseCase useCase = newUseCase(credentialRepository, personRepository, hashPort);

			assertThatThrownBy(() -> useCase.execute(new AuthenticateUserCommand(EMAIL, PASSWORD)))
				.isInstanceOf(InvalidCredentialsException.class);
		}

		@Test
		@DisplayName("lanza InvalidCredentialsException cuando la credencial no es local")
		void throwsWhenNotLocal() {
			InMemoryCredentialRepository credentialRepository = new InMemoryCredentialRepository();
			credentialRepository.add(credential("hash:Str0ng!P@ssw0rd", true, AuthenticationType.GOOGLE));

			InMemoryPersonRepository personRepository = new InMemoryPersonRepository();
			personRepository.add(person());

			FakeHashPort hashPort = new FakeHashPort();
			hashPort.setMatchResult(true);

			AuthenticateUserUseCase useCase = newUseCase(credentialRepository, personRepository, hashPort);

			assertThatThrownBy(() -> useCase.execute(new AuthenticateUserCommand(EMAIL, PASSWORD)))
				.isInstanceOf(InvalidCredentialsException.class);
		}
	}
}
