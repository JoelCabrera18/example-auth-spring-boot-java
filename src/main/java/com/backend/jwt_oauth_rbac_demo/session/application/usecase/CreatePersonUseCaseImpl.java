package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.CredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.PersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.CreatePersonCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.CreatePersonUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.CreatePersonResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.PasswordHash;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.HashPort;

/**
 * Implementación del caso de uso de creación de persona y credencial.
 *
 * Crea una persona con sus datos personales y una credencial de autenticación
 * vinculada a ella. La contraseña se hashea antes de persistir.
 */
@Service
public class CreatePersonUseCaseImpl extends CreatePersonUseCase {

	private final PersonRepository personRepository;
	private final CredentialRepository credentialRepository;
	private final HashPort hashPort;

	public CreatePersonUseCaseImpl(
		PersonRepository personRepository,
		CredentialRepository credentialRepository,
		HashPort hashPort
	) {
		if (personRepository == null) {
			throw new IllegalArgumentException("The person repository cannot be null");
		}
		if (credentialRepository == null) {
			throw new IllegalArgumentException("The credential repository cannot be null");
		}
		if (hashPort == null) {
			throw new IllegalArgumentException("The hash port cannot be null");
		}
		this.personRepository = personRepository;
		this.credentialRepository = credentialRepository;
		this.hashPort = hashPort;
	}

	@Override
	@Transactional
	public CreatePersonResult execute(CreatePersonCommand command) {
		if (command == null) {
			throw new IllegalArgumentException("The command cannot be null");
		}

		// Verificar que el email no exista ya
		if (credentialRepository.findByEmail(new Email(command.email())).isPresent()) {
			throw new IllegalArgumentException("Ya existe una credencial con el correo: " + command.email());
		}

		// Crear la persona
		Person person = Person.create(
			command.personCode(),
			Name.of(command.firstName()),
			Name.of(command.lastName()),
			new Email(command.email()),
			null, // birthDate
			null, // photo
			command.availabilityState()
		);

		Person personSaved = personRepository.create(person);

		// Hashear la contraseña
		String passwordHash = hashPort.hash(command.password());

		// Crear la credencial vinculada a la persona
		Credential credential = Credential.create(
			command.credentialCode(),
			personSaved.getPersonId(),
			new Email(command.email()),
			new PasswordHash(passwordHash),
			AuthenticationType.LOCAL,
			true, // enabled
			null  // lastAuthenticatedAt
		);

		Credential credentialSaved = credentialRepository.create(credential);

		return new CreatePersonResult(
			personSaved.getPersonCode(),
			credentialSaved.getCredentialCode()
		);
	}
}
