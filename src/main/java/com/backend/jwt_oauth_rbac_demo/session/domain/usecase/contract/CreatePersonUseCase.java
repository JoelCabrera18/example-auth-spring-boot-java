package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.CreatePersonCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.CreatePersonResult;

/**
 * Caso de uso: crear persona y su credencial asociada.
 *
 * Crea una persona con sus datos personales y una credencial de autenticación
 * vinculada a ella. La contraseña se hashea antes de persistir.
 *
 * Puertos de salida que consume: PersonRepository, CredentialRepository, HashPort.
 */
public abstract class CreatePersonUseCase {

	public abstract CreatePersonResult execute(CreatePersonCommand command);
}
