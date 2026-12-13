package com.backend.jwt_oauth_rbac_demo.session.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

/**
 * Comando para crear una persona y su credencial de autenticación.
 */
public record CreatePersonCommand(

	Code personCode,
	Code credentialCode,
	String firstName,
	String lastName,
	String email,
	String password,
	String availabilityState

) {

	public CreatePersonCommand {
		if (personCode == null) {
			throw new IllegalArgumentException("El código de persona no puede ser nulo");
		}
		if (credentialCode == null) {
			throw new IllegalArgumentException("El código de credencial no puede ser nulo");
		}
		if (firstName == null || firstName.isBlank()) {
			throw new IllegalArgumentException("El nombre no puede ser nulo ni vacío");
		}
		if (lastName == null || lastName.isBlank()) {
			throw new IllegalArgumentException("El apellido no puede ser nulo ni vacío");
		}
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("El correo no puede ser nulo ni vacío");
		}
		if (password == null || password.isBlank()) {
			throw new IllegalArgumentException("La contraseña no puede ser nula ni vacía");
		}
		if (availabilityState == null || availabilityState.isBlank()) {
			throw new IllegalArgumentException("El estado de disponibilidad no puede ser nulo ni vacío");
		}
	}
}
