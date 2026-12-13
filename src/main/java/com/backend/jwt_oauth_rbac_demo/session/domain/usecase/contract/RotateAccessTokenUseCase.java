package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.RotateAccessTokenCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.RotateAccessTokenResult;

/**
 * Caso de uso: rotar access token.
 *
 * Sustituye el access token vigente de una sesión ACTIVE; el anterior queda
 * invalidado. Exige que la sesión ya tenga tokens vinculados.
 *
 * Puertos de salida que consume: SessionRepository, AccessTokenPort.
 */
public abstract class RotateAccessTokenUseCase {

	public abstract RotateAccessTokenResult execute(RotateAccessTokenCommand command);
}
