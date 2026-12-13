package com.backend.jwt_oauth_rbac_demo.auth.domain.entity;

import com.backend.jwt_oauth_rbac_demo.auth.domain.event.PersonCreatedEvent;
import com.backend.jwt_oauth_rbac_demo.auth.domain.event.PersonUpdatedEvent;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonAvailabilityStateRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonCodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonEmailRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonFirstNameRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonIdRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonLastNameRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.PhotoUrl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(makeFinal = false, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "personId")
@ToString(exclude = "domainEvents")
public class Person {

	Long personId;
	Code personCode;
	Name firstName;
	Name lastName;
	Email email;
	LocalDate birthDate;
	PhotoUrl photo;
	String availabilityState;

	private final List<Object> domainEvents = new ArrayList<>();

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
			throw new PersonCodeRequiredException("El code de la persona no puede ser nulo");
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

		this.domainEvents.add(new PersonCreatedEvent(this.personCode.value(), this.email.value()));
	}

	/**
	 * Crea una nueva persona durante el proceso de signup.
	 * El personId es null porque aún no se ha persistido en la base de datos;
	 * se asignará después de la inserción. El personCode es obligatorio
	 * (UUID generado por el backend) y sirve como identificador de negocio.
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

	/**
	 * Reconstitúye una persona ya existente desde la base de datos.
	 * El personId es obligatorio porque se necesita para armar relaciones (foreign keys).
	 * Tanto personId como personCode ya están asignados por la persistencia.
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
			throw new PersonIdRequiredException("El id de la persona es obligatorio al reconstitutir desde la base de datos");
		}
		return new Person(personId, personCode, firstName, lastName, email, birthDate, photo, availabilityState);
	}

	public void updateAvailabilityState(String availabilityState) {
		if (availabilityState == null || availabilityState.isBlank()) {
			throw new PersonAvailabilityStateRequiredException("El estado de disponibilidad no puede ser nulo ni vacío");
		}
		this.availabilityState = availabilityState;
		this.domainEvents.add(new PersonUpdatedEvent(this.personCode.value(), "availabilityState"));
	}

	public void updatePhoto(PhotoUrl photo) {
		this.photo = photo;
		this.domainEvents.add(new PersonUpdatedEvent(this.personCode.value(), "photo"));
	}

	public List<Object> domainEvents() {
		return List.copyOf(domainEvents);
	}

	public void clearDomainEvents() {
		this.domainEvents.clear();
	}

	public Map<String, Object> toPrimitives() {
		Map<String, Object> primitives = new HashMap<>();
		primitives.put("personId", this.personId);
		primitives.put("personCode", this.personCode != null ? this.personCode.value() : null);
		primitives.put("firstName", this.firstName != null ? this.firstName.value() : null);
		primitives.put("lastName", this.lastName != null ? this.lastName.value() : null);
		primitives.put("email", this.email != null ? this.email.value() : null);
		primitives.put("birthDate", this.birthDate != null ? this.birthDate.toString() : null);
		primitives.put("photo", this.photo != null ? this.photo.value() : null);
		primitives.put("availabilityState", this.availabilityState);
		return primitives;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		Person person = (Person) o;
		return Objects.equals(personId, person.personId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(personId);
	}
}
