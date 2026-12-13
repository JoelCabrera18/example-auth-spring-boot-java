package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import org.springframework.stereotype.Service;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidCredentialsException;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.CredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.PersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.AuthenticateUserCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.AuthenticateUserUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.AuthenticateUserResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.HashPort;

/**
 * Implementación del caso de uso de autenticación de usuario.
 *
 * Busca la credencial por correo, delega la verificación de la contraseña en
 * la entidad Credential y devuelve la persona junto con la credencial
 * autenticada. Todos los fallos lanzan InvalidCredentialsException para no
 * revelar cuál falló.
 */
@Service
public class AuthenticateUserUseCaseImpl extends AuthenticateUserUseCase {

	private final CredentialRepository credentialRepository;
	private final PersonRepository personRepository;
	private final HashPort hashPort;

	public AuthenticateUserUseCaseImpl(
		CredentialRepository credentialRepository,
		PersonRepository personRepository,
		HashPort hashPort
	) {
		if (credentialRepository == null) {
			throw new IllegalArgumentException("The credential repository cannot be null");
		}
		if (personRepository == null) {
			throw new IllegalArgumentException("The person repository cannot be null");
		}
		if (hashPort == null) {
			throw new IllegalArgumentException("The hash port cannot be null");
		}
		this.credentialRepository = credentialRepository;
		this.personRepository = personRepository;
		this.hashPort = hashPort;
	}

	@Override
	public AuthenticateUserResult execute(AuthenticateUserCommand command) {
		if (command == null) {
			throw new IllegalArgumentException("The command cannot be null");
		}

		Credential credential = credentialRepository.findByEmail(command.email())
			.orElseThrow(() -> new InvalidCredentialsException("Credenciales inválidas"));

		credential.authenticate(command.password(), hashPort);

		Person person = personRepository.findById(credential.getPersonId())
			.orElseThrow(() -> new InvalidCredentialsException("Credenciales inválidas"));

		return new AuthenticateUserResult(person, credential);
	}
}
