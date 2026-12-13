package com.backend.jwt_oauth_rbac_demo.auth.domain.usecase.command;

import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.PhotoUrl;

import java.time.LocalDate;

public record CreatePersonCommand(

	String id,
	Name firstName,
	Name lastName,
	Email email,
	LocalDate birthDate,
	PhotoUrl photo,
	String availabilityState

) {

	public CreatePersonCommand {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("The id cannot be null or empty");
		}
		if (firstName == null) {
			throw new IllegalArgumentException("The first name cannot be null");
		}
		if (lastName == null) {
			throw new IllegalArgumentException("The last name cannot be null");
		}
		if (email == null) {
			throw new IllegalArgumentException("The email cannot be null");
		}
		if (birthDate == null) {
			throw new IllegalArgumentException("The birth date cannot be null");
		}
		if (availabilityState == null || availabilityState.isBlank()) {
			throw new IllegalArgumentException("The availability state cannot be null or empty");
		}
	}
}
