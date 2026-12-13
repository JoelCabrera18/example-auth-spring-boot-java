package com.backend.jwt_oauth_rbac_demo.session.domain.entity;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonAvailabilityStateRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonCodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonEmailRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonFirstNameRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonIdRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonLastNameRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.PhotoUrl;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

/**
 * Entidad de apoyo con los datos personales del usuario.
 *
 * En el contexto Session es de solo lectura: se reconstruye desde la
 * persistencia y ningún caso de uso actual la modifica. No tiene eventos de
 * dominio porque no ejecuta comportamiento aquí.
 */
@Getter
@FieldDefaults(makeFinal = false, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "personCode")
@ToString
public class Person {

	Long personId;
	Code personCode;
	Name firstName;
	Name lastName;
	Email email;
	LocalDate birthDate;
	PhotoUrl photo;
	String availabilityState;

	private Person(
		Long personId,
		Code personCode,
		Name firstName,
		Name lastName,
		Email email,
		LocalDate birthDate,
		PhotoUrl photo,
		String availabilityState
	) {
		if (personCode == null) {
			throw new PersonCodeRequiredException("El código de la persona no puede ser nulo");
		}
		if (firstName == null) {
			throw new PersonFirstNameRequiredException("El nombre no puede ser nulo");
		}
		if (lastName == null) {
			throw new PersonLastNameRequiredException("El apellido no puede ser nulo");
		}
		if (email == null) {
			throw new PersonEmailRequiredException("El correo no puede ser nulo");
		}
		if (availabilityState == null || availabilityState.isBlank()) {
			throw new PersonAvailabilityStateRequiredException("El estado de disponibilidad no puede ser nulo ni vacío");
		}
		this.personId = personId;
		this.personCode = personCode;
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.birthDate = birthDate;
		this.photo = photo;
		this.availabilityState = availabilityState;
	}

	/**
	 * Reconstruye una persona existente desde la persistencia.
	 */
	public static Person reconstitute(
		Long personId,
		Code personCode,
		Name firstName,
		Name lastName,
		Email email,
		LocalDate birthDate,
		PhotoUrl photo,
		String availabilityState
	) {
		if (personId == null) {
			throw new PersonIdRequiredException("El id de la persona es obligatorio al reconstituir desde la base de datos");
		}
		return new Person(personId, personCode, firstName, lastName, email, birthDate, photo, availabilityState);
	}

	/**
	 * Crea una persona nueva.
	 *
	 * El identificador de persistencia aún no existe: se asigna al guardar.
	 */
	public static Person create(
		Code personCode,
		Name firstName,
		Name lastName,
		Email email,
		LocalDate birthDate,
		PhotoUrl photo,
		String availabilityState
	) {
		return new Person(null, personCode, firstName, lastName, email, birthDate, photo, availabilityState);
	}

	public Map<String, Object> toPrimitives() {
		Map<String, Object> primitives = new HashMap<>();
		primitives.put("personId", this.personId);
		primitives.put("personCode", this.personCode.value());
		primitives.put("firstName", this.firstName.value());
		primitives.put("lastName", this.lastName.value());
		primitives.put("email", this.email.value());
		primitives.put("birthDate", this.birthDate != null ? this.birthDate.toString() : null);
		primitives.put("photo", this.photo != null ? this.photo.value() : null);
		primitives.put("availabilityState", this.availabilityState);
		return primitives;
	}
}
