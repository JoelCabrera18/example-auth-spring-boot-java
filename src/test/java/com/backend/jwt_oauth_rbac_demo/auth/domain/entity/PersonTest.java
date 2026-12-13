package com.backend.jwt_oauth_rbac_demo.auth.domain.entity;

import com.backend.jwt_oauth_rbac_demo.auth.domain.event.PersonCreatedEvent;
import com.backend.jwt_oauth_rbac_demo.auth.domain.event.PersonUpdatedEvent;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonAvailabilityStateRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonCodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonEmailRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonFirstNameRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.PersonLastNameRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.Name;
import com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject.PhotoUrl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Person entity (rich domain model)")
class PersonTest {

	@Test
	@DisplayName("debe crear una persona mediante create() en signup")
	void shouldCreatePersonViaCreate() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			PhotoUrl.of("https://ejemplo.com/foto.jpg"),
			"disponible"
		);
		assertNotNull(person);
		assertNull(person.getPersonId()); // aún no persistido
		assertNotNull(person.getPersonCode());
		assertEquals("Juan", person.getFirstName().value());
		assertEquals("Pérez", person.getLastName().value());
		assertEquals("juan@ejemplo.com", person.getEmail().value());
		assertEquals(LocalDate.of(1990, 1, 15), person.getBirthDate());
		assertEquals("https://ejemplo.com/foto.jpg", person.getPhoto().value());
		assertEquals("disponible", person.getAvailabilityState());
		assertEquals(1, person.domainEvents().size());
		assertInstanceOf(PersonCreatedEvent.class, person.domainEvents().get(0));
	}

	@Test
	@DisplayName("debe permitir personId nulo en create() (opcional hasta persistir)")
	void shouldAllowNullPersonIdOnCreate() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			null,
			"disponible"
		);
		assertNull(person.getPersonId());
		assertNotNull(person);
	}

	@Test
	@DisplayName("debe permitir foto nula en create()")
	void shouldAllowNullPhotoOnCreate() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			null,
			"disponible"
		);
		assertNull(person.getPhoto());
		assertNotNull(person);
	}

	@Test
	@DisplayName("debe rechazar personCode nulo en create()")
	void shouldRejectNullPersonCodeOnCreate() {
		assertThrows(PersonCodeRequiredException.class, () -> Person.create(
			null,
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			null,
			"disponible"
		));
	}

	@Test
	@DisplayName("debe rechazar firstName nulo en create()")
	void shouldRejectNullFirstNameOnCreate() {
		assertThrows(PersonFirstNameRequiredException.class, () -> Person.create(
			Code.of(UUID.randomUUID().toString()),
			null,
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			null,
			"disponible"
		));
	}

	@Test
	@DisplayName("debe rechazar lastName nulo en create()")
	void shouldRejectNullLastNameOnCreate() {
		assertThrows(PersonLastNameRequiredException.class, () -> Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			null,
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			null,
			"disponible"
		));
	}

	@Test
	@DisplayName("debe rechazar email nulo en create()")
	void shouldRejectNullEmailOnCreate() {
		assertThrows(PersonEmailRequiredException.class, () -> Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			null,
			LocalDate.of(1990, 1, 15),
			null,
			"disponible"
		));
	}

	@Test
	@DisplayName("debe rechazar availabilityState nulo en create()")
	void shouldRejectNullAvailabilityStateOnCreate() {
		assertThrows(PersonAvailabilityStateRequiredException.class, () -> Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			null,
			null
		));
	}

	@Test
	@DisplayName("debe rechazar availabilityState en blanco en create()")
	void shouldRejectBlankAvailabilityStateOnCreate() {
		assertThrows(PersonAvailabilityStateRequiredException.class, () -> Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			null,
			"   "
		));
	}

	@Test
	@DisplayName("debe actualizar el estado de disponibilidad y emitir evento")
	void shouldUpdateAvailabilityStateAndEmitEvent() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			null,
			"disponible"
		);
		person.clearDomainEvents();

		person.updateAvailabilityState("ocupado");

		assertEquals("ocupado", person.getAvailabilityState());
		List<Object> events = person.domainEvents();
		assertEquals(1, events.size());
		assertInstanceOf(PersonUpdatedEvent.class, events.get(0));
		PersonUpdatedEvent evt = (PersonUpdatedEvent) events.get(0);
		assertEquals("availabilityState", evt.getField());
	}

	@Test
	@DisplayName("debe actualizar la foto y emitir evento")
	void shouldUpdatePhotoAndEmitEvent() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			null,
			"disponible"
		);
		person.clearDomainEvents();

		person.updatePhoto(PhotoUrl.of("https://ejemplo.com/nueva.jpg"));

		assertEquals("https://ejemplo.com/nueva.jpg", person.getPhoto().value());
		List<Object> events = person.domainEvents();
		assertEquals(1, events.size());
		assertInstanceOf(PersonUpdatedEvent.class, events.get(0));
	}

	@Test
	@DisplayName("debe serializar a primitivos mediante toPrimitives()")
	void shouldSerializeToPrimitives() {
		Person person = Person.create(
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			PhotoUrl.of("https://ejemplo.com/foto.jpg"),
			"disponible"
		);

		Map<String, Object> primitives = person.toPrimitives();

		assertNull(primitives.get("personId")); // aún no persistido
		assertNotNull(primitives.get("personCode"));
		assertEquals("Juan", primitives.get("firstName"));
		assertEquals("Pérez", primitives.get("lastName"));
		assertEquals("juan@ejemplo.com", primitives.get("email"));
		assertEquals("disponible", primitives.get("availabilityState"));
		assertEquals("https://ejemplo.com/foto.jpg", primitives.get("photo"));
	}

	@Test
	@DisplayName("debe reconstituirse desde BD con personId y personCode")
	void shouldReconstituteFromDatabase() {
		Person person = Person.reconstitute(
			1L,
			Code.of(UUID.randomUUID().toString()),
			Name.of("Juan"),
			Name.of("Pérez"),
			Email.of("juan@ejemplo.com"),
			LocalDate.of(1990, 1, 15),
			PhotoUrl.of("https://ejemplo.com/foto.jpg"),
			"disponible"
		);
		assertNotNull(person);
		assertEquals(1L, person.getPersonId());
		assertNotNull(person.getPersonCode());
		assertEquals("Juan", person.getFirstName().value());
		assertEquals("Pérez", person.getLastName().value());
		assertEquals("juan@ejemplo.com", person.getEmail().value());
		assertEquals(LocalDate.of(1990, 1, 15), person.getBirthDate());
		assertEquals("https://ejemplo.com/foto.jpg", person.getPhoto().value());
		assertEquals("disponible", person.getAvailabilityState());
		assertEquals(1, person.domainEvents().size());
		assertInstanceOf(PersonCreatedEvent.class, person.domainEvents().get(0));
	}

	@Test
	@DisplayName("debe ser igual por identidad (personId)")
	void shouldBeEqualByIdentity() {
		Code code1 = Code.of(UUID.randomUUID().toString());
		Code code2 = Code.of(UUID.randomUUID().toString());
		Person p1 = Person.reconstitute(1L, code1, Name.of("Juan"), Name.of("Pérez"), Email.of("a@b.com"), null, null, "disponible");
		Person p2 = Person.reconstitute(1L, code2, Name.of("Otro"), Name.of("Distinto"), Email.of("x@y.com"), null, null, "disponible");
		assertEquals(p1, p2);
	}

	@Test
	@DisplayName("debe limpiar los eventos de dominio")
	void shouldClearDomainEvents() {
		Person person = Person.create(Code.of(UUID.randomUUID().toString()), Name.of("Juan"), Name.of("Pérez"), Email.of("a@b.com"), null, null, "disponible");
		assertFalse(person.domainEvents().isEmpty());
		person.clearDomainEvents();
		assertTrue(person.domainEvents().isEmpty());
	}
}
