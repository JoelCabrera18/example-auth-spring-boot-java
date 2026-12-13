package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("UserProfileCodeRequiredException")
class UserProfileCodeRequiredExceptionTest {

	@Test
	@DisplayName("es una DomainException")
	void isADomainException() {
		UserProfileCodeRequiredException ex = new UserProfileCodeRequiredException("code de perfil requerido");
		assertInstanceOf(DomainException.class, ex);
	}

	@Test
	@DisplayName("tiene el mensaje proporcionado")
	void hasProvidedMessage() {
		UserProfileCodeRequiredException ex = new UserProfileCodeRequiredException("code de perfil requerido");
		assertEquals("code de perfil requerido", ex.getMessage());
		assertNotNull(ex.getMessage());
	}

	@Test
	@DisplayName("admite causa")
	void acceptsCause() {
		RuntimeException cause = new RuntimeException("causa raíz");
		UserProfileCodeRequiredException ex = new UserProfileCodeRequiredException("envuelto", cause);
		assertEquals(cause, ex.getCause());
		assertTrue(ex.getMessage().contains("envuelto"));
	}
}
