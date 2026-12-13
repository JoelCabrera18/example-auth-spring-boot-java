package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("UserExternalIdentitySubjectIdRequiredException")
class UserExternalIdentitySubjectIdRequiredExceptionTest {

	@Test
	@DisplayName("es una DomainException")
	void isADomainException() {
		UserExternalIdentitySubjectIdRequiredException ex = new UserExternalIdentitySubjectIdRequiredException("identificador del sujeto requerido");
		assertInstanceOf(DomainException.class, ex);
	}

	@Test
	@DisplayName("tiene el mensaje proporcionado")
	void hasProvidedMessage() {
		UserExternalIdentitySubjectIdRequiredException ex = new UserExternalIdentitySubjectIdRequiredException("identificador del sujeto requerido");
		assertEquals("identificador del sujeto requerido", ex.getMessage());
		assertNotNull(ex.getMessage());
	}

	@Test
	@DisplayName("admite causa")
	void acceptsCause() {
		RuntimeException cause = new RuntimeException("causa raíz");
		UserExternalIdentitySubjectIdRequiredException ex = new UserExternalIdentitySubjectIdRequiredException("envuelto", cause);
		assertEquals(cause, ex.getCause());
		assertTrue(ex.getMessage().contains("envuelto"));
	}
}
