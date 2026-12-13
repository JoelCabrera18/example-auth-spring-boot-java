package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.contract;

import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command.GenerateTokensCommand;
import com.backend.jwt_oauth_rbac_demo.session.domain.usecase.result.GenerateTokensResult;

/**
 * Caso de uso: generar tokens (access y refresh).
 *
 * Para una sesión ACTIVE emite el token de acceso firmado por el backend y un
 * refresh token opaco. Solo el hash del refresh token se persiste en la sesión;
 * el valor en texto plano se devuelve una única vez.
 *
 * Puertos de salida que consume: SessionRepository, PersonRepository,
 * CredentialRepository, AccessTokenPort, RefreshTokenPort.
 */
public abstract class GenerateTokensUseCase {

	public abstract GenerateTokensResult execute(GenerateTokensCommand command);
}
