package com.backend.jwt_oauth_rbac_demo.session.application.signin;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Person;
import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.AuthenticateUserCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.CreateSessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.GenerateTokensCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.AuthenticateUserUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.CreateSessionUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract.GenerateTokensUseCase;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.AuthenticateUserResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.CreateSessionResult;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.GenerateTokensResult;

/**
 * Servicio de aplicación de inicio de sesión.
 *
 * Orquesta los tres casos de uso de dominio y construye la proyección mínima
 * de la sesión del usuario. No conoce los adaptadores: recibe los casos de uso
 * por constructor y la infraestructura decide cómo cablearlos.
 *
 * Si la autenticación falla, la excepción de dominio se propaga y no se crea
 * ninguna sesión. Si la creación de sesión tiene éxito y la emisión de tokens
 * falla, queda una sesión activa sin tokens, inutilizable y sin refresh token
 * que presentar; expira por sí sola.
 */
@Service
public class SignInService extends SignIn {

	private final AuthenticateUserUseCase authenticateUser;
	private final CreateSessionUseCase createSession;
	private final GenerateTokensUseCase generateTokens;

	public SignInService(
		AuthenticateUserUseCase authenticateUser,
		CreateSessionUseCase createSession,
		GenerateTokensUseCase generateTokens
	) {
		if (authenticateUser == null) {
			throw new IllegalArgumentException("The authenticate user use case cannot be null");
		}
		if (createSession == null) {
			throw new IllegalArgumentException("The create session use case cannot be null");
		}
		if (generateTokens == null) {
			throw new IllegalArgumentException("The generate tokens use case cannot be null");
		}
		this.authenticateUser = authenticateUser;
		this.createSession = createSession;
		this.generateTokens = generateTokens;
	}

	@Override
	@Transactional
	public SignInResult execute(SignInCommand command) {
		if (command == null) {
			throw new IllegalArgumentException("The command cannot be null");
		}

		AuthenticateUserResult authenticated = this.authenticateUser.execute(
			new AuthenticateUserCommand(command.email(), command.password())
		);
		Person person = authenticated.person();
		Credential credential = authenticated.credential();

		CreateSessionResult created = this.createSession.execute(
			new CreateSessionCommand(person.getPersonCode(), credential.getCredentialCode())
		);
		Session session = created.session();

		GenerateTokensResult tokens = this.generateTokens.execute(
			new GenerateTokensCommand(session.getSessionCode())
		);

		return new SignInResult(
			new SignInResult.UserSummary(
				person.getPersonCode().value(),
				person.getFirstName().value(),
				person.getLastName().value(),
				person.getEmail().value()
			),
			new SignInResult.SessionSummary(
				session.getSessionCode().value(),
				session.getStatus(),
				session.getAuthenticationType(),
				session.getCreatedAt(),
				tokens.sessionExpiresAt()
			),
			new SignInResult.TokenSummary(
				SignInResult.TokenSummary.BEARER,
				tokens.accessToken().value(),
				tokens.accessToken().tokenId().value(),
				tokens.accessToken().issuedAt(),
				tokens.accessToken().expiresAt(),
				tokens.refreshToken().value(),
				tokens.sessionExpiresAt()
			)
		);
	}
}
