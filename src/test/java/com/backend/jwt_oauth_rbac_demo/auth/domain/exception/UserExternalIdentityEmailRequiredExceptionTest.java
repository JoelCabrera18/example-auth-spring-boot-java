package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("UserExternalIdentityEmailRequiredException")
class UserExternalIdentityEmailRequiredExceptionTest {

	@Test
	@DisplayName("es una DomainException")
	void isADomainException() {
		UserExternalIdentityEmailRequiredException ex = new UserExternalIdentityEmailRequiredException("correo requerido");
		assertInstanceOf(DomainException.class, ex);
	}

	@Test
	@DisplayName("tiene el mensaje proporcionado")
	void hasProvidedMessage() {
		UserExternalIdentityEmailRequiredException ex = new UserExternalIdentityEmailRequiredException("correo requerido");
		assertEquals("correo requerido", ex.getMessage());
		assertNotNull(ex.getMessage());
	}

	@Test
	@DisplayName("admite causa")
	void acceptsCause() {
		RuntimeException cause = new RuntimeException("causa raíz");
		UserExternalIdentityEmailRequiredException ex = new UserExternalIdentityEmailRequiredException("envuelto", cause);
		assertEquals(cause, ex.getCause());
		assertTrue(ex.getMessage().contains("envuelto"));
	}
}
