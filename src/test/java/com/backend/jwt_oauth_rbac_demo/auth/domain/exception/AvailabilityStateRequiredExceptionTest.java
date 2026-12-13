package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("AvailabilityStateRequiredException")
class AvailabilityStateRequiredExceptionTest {

	@Test
	@DisplayName("es una DomainException")
	void isADomainException() {
		AvailabilityStateRequiredException ex = new AvailabilityStateRequiredException("estado de disponibilidad requerido");
		assertInstanceOf(DomainException.class, ex);
	}

	@Test
	@DisplayName("tiene el mensaje proporcionado")
	void hasProvidedMessage() {
		AvailabilityStateRequiredException ex = new AvailabilityStateRequiredException("estado de disponibilidad requerido");
		assertEquals("estado de disponibilidad requerido", ex.getMessage());
		assertNotNull(ex.getMessage());
	}

	@Test
	@DisplayName("admite causa")
	void acceptsCause() {
		RuntimeException cause = new RuntimeException("causa raíz");
		AvailabilityStateRequiredException ex = new AvailabilityStateRequiredException("envuelto", cause);
		assertEquals(cause, ex.getCause());
		assertTrue(ex.getMessage().contains("envuelto"));
	}
}
