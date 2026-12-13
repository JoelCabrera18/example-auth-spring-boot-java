package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("UserExternalIdentityCodeRequiredException")
class UserExternalIdentityCodeRequiredExceptionTest {

	@Test
	@DisplayName("es una DomainException")
	void isADomainException() {
		UserExternalIdentityCodeRequiredException ex = new UserExternalIdentityCodeRequiredException("code de identidad externa requerido");
		assertInstanceOf(DomainException.class, ex);
	}

	@Test
	@DisplayName("tiene el mensaje proporcionado")
	void hasProvidedMessage() {
		UserExternalIdentityCodeRequiredException ex = new UserExternalIdentityCodeRequiredException("code de identidad externa requerido");
		assertEquals("code de identidad externa requerido", ex.getMessage());
		assertNotNull(ex.getMessage());
	}

	@Test
	@DisplayName("admite causa")
	void acceptsCause() {
		RuntimeException cause = new RuntimeException("causa raíz");
		UserExternalIdentityCodeRequiredException ex = new UserExternalIdentityCodeRequiredException("envuelto", cause);
		assertEquals(cause, ex.getCause());
		assertTrue(ex.getMessage().contains("envuelto"));
	}
}
