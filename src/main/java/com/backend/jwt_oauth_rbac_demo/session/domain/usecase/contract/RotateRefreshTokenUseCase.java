package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.RotateRefreshTokenCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.RotateRefreshTokenResult;

/**
 * Caso de uso: rotar refresh token.
 *
 * Sustituye el hash del refresh token vigente de una sesión ACTIVE; el hash
 * anterior queda invalidado. Exige que la sesión ya tenga tokens vinculados.
 *
 * Puertos de salida que consume: SessionRepository, RefreshTokenPort, HashPort.
 */
public abstract class RotateRefreshTokenUseCase {

	public abstract RotateRefreshTokenResult execute(RotateRefreshTokenCommand command);
}
