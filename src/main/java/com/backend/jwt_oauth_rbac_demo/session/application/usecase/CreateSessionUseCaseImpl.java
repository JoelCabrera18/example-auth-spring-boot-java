package com.backend.jwt_oauth_rbac_demo.session.application.usecase;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CredentialPersonMismatchException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.CredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.PersonRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.SessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.CreateSessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.CreateSessionUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.CreateSessionResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Implementación del caso de uso de creación de sesión.
 *
 * Valida que la persona y la credencial existen y están relacionadas, crea el
 * agregado Session en estado ACTIVE y lo persiste. La sesión nace sin tokens;
 * los tokens se vinculan en GenerateTokensUseCase.
 */
@Service
public class CreateSessionUseCaseImpl extends CreateSessionUseCase {

	private static final long SESSION_TTL_SECONDS = 3600;

	private final SessionRepository sessionRepository;
	private final PersonRepository personRepository;
	private final CredentialRepository credentialRepository;

	public CreateSessionUseCaseImpl(
		SessionRepository sessionRepository,
		PersonRepository personRepository,
		CredentialRepository credentialRepository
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
		this.sessionRepository = sessionRepository;
		this.personRepository = personRepository;
		this.credentialRepository = credentialRepository;
	}

	@Override
	@Transactional
	public CreateSessionResult execute(CreateSessionCommand command) {
		if (command == null) {
			throw new IllegalArgumentException("The command cannot be null");
		}

		Person person = personRepository.findByCode(command.personCode())
			.orElseThrow(() -> new PersonNotFoundException(
				"No se encontró la persona con código " + command.personCode()
			));

		Credential credential = credentialRepository.findByCode(command.credentialCode())
			.orElseThrow(() -> new CredentialNotFoundException(
				"No se encontró la credencial con código " + command.credentialCode()
			));

		if (!credential.getPersonId().equals(person.getPersonId())) {
			throw new CredentialPersonMismatchException(
				"La credencial no pertenece a la persona indicada"
			);
		}

		Code sessionCode = Code.generate();
		Instant createdAt = Instant.now();
		Instant expiresAt = createdAt.plus(SESSION_TTL_SECONDS, ChronoUnit.SECONDS);

		Session session = Session.start(
			sessionCode,
			person.getPersonId(),
			credential.getCredentialId(),
			credential.getAuthenticationType(),
			createdAt,
			expiresAt
		);

		sessionRepository.create(session);

		return new CreateSessionResult(session);
	}
}
