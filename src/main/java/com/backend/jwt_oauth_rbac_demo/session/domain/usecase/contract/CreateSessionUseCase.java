package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.CreateSessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.CreateSessionResult;

/**
 * Caso de uso: crear sesión.
 *
 * Crea el agregado Session en estado ACTIVE para una persona y una credencial
 * ya autenticadas, y lo persiste.
 *
 * Puertos de salida que consume: SessionRepository, PersonRepository,
 * CredentialRepository.
 *
 * La sesión se crea sin refresh token asociado; el hash del refresh token se
 * vincula cuando GenerateTokensUseCase emite los tokens.
 */
public abstract class CreateSessionUseCase {

	public abstract CreateSessionResult execute(CreateSessionCommand command);
}
