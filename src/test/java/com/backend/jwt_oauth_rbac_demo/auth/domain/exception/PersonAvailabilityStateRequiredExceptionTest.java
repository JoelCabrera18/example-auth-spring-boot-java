package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("PersonAvailabilityStateRequiredException")
class PersonAvailabilityStateRequiredExceptionTest {

	@Test
	@DisplayName("es una DomainException")
	void isADomainException() {
		PersonAvailabilityStateRequiredException ex = new PersonAvailabilityStateRequiredException("estado de disponibilidad requerido");
		assertInstanceOf(DomainException.class, ex);
	}

	@Test
	@DisplayName("tiene el mensaje proporcionado")
	void hasProvidedMessage() {
		PersonAvailabilityStateRequiredException ex = new PersonAvailabilityStateRequiredException("estado de disponibilidad requerido");
		assertEquals("estado de disponibilidad requerido", ex.getMessage());
		assertNotNull(ex.getMessage());
	}

	@Test
	@DisplayName("admite causa")
	void acceptsCause() {
		RuntimeException cause = new RuntimeException("causa raíz");
		PersonAvailabilityStateRequiredException ex = new PersonAvailabilityStateRequiredException("envuelto", cause);
		assertEquals(cause, ex.getCause());
		assertTrue(ex.getMessage().contains("envuelto"));
	}
}
