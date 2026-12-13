package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.AuthenticateUserCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.AuthenticateUserResult;

/**
 * Caso de uso: autenticar usuario.
 *
 * Valida las credenciales locales (correo + contraseña) contra la entidad
 * Credential y devuelve la persona y la credencial autenticadas.
 *
 * Puertos de salida que consume: CredentialRepository, PersonRepository, HashPort.
 *
 * No crea sesión ni emite tokens: esas responsabilidades pertenecen a
 * CreateSessionUseCase y GenerateTokensUseCase.
 */
public abstract class AuthenticateUserUseCase {

	public abstract AuthenticateUserResult execute(AuthenticateUserCommand command);
}
