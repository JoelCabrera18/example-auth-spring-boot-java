package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.RevokeSessionCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.RevokeSessionResult;

/**
 * Caso de uso: revocar sesión.
 *
 * Verifica que la sesión esté ACTIVE y que el refresh token presentado
 * corresponda al hash almacenado, y luego la lleva al estado terminal REVOKED.
 *
 * Puertos de salida que consume: SessionRepository, HashPort.
 */
public abstract class RevokeSessionUseCase {

	public abstract RevokeSessionResult execute(RevokeSessionCommand command);
}
