package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("InvalidPhotoUrlException")
class InvalidPhotoUrlExceptionTest {

	@Test
	@DisplayName("es una DomainException")
	void isADomainException() {
		InvalidPhotoUrlException ex = new InvalidPhotoUrlException("URL inválida");
		assertInstanceOf(DomainException.class, ex);
	}

	@Test
	@DisplayName("tiene el mensaje proporcionado")
	void hasProvidedMessage() {
		InvalidPhotoUrlException ex = new InvalidPhotoUrlException("URL inválida");
		assertEquals("URL inválida", ex.getMessage());
		assertNotNull(ex.getMessage());
	}

	@Test
	@DisplayName("admite causa")
	void acceptsCause() {
		RuntimeException cause = new RuntimeException("causa raíz");
		InvalidPhotoUrlException ex = new InvalidPhotoUrlException("envuelto", cause);
		assertEquals(cause, ex.getCause());
		assertTrue(ex.getMessage().contains("envuelto"));
	}
}
