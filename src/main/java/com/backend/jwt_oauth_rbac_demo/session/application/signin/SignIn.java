package com.backend.jwt_oauth_rbac_demo.session.application.signin;

/**
 * Contrato del servicio de aplicación de inicio de sesión.
 *
 * Orquesta, en orden, los casos de uso de dominio:
 * autenticar usuario, crear sesión y generar tokens.
 */
public abstract class SignIn {

	public abstract SignInResult execute(SignInCommand command);
}
