package com.backend.jwt_oauth_rbac_demo.auth.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Domain exceptions")
class DomainExceptionTest {

	@Test
	@DisplayName("DomainException es un RuntimeException")
	void domainExceptionIsRuntimeException() {
		DomainException ex = new DomainException("error de dominio");
		assertInstanceOf(RuntimeException.class, ex);
		assertNotNull(ex.getMessage());
		assertEquals("error de dominio", ex.getMessage());
	}

	@Test
	@DisplayName("InvalidCredentialsException es un DomainException")
	void invalidCredentialsExceptionIsDomainException() {
		InvalidCredentialsException ex = new InvalidCredentialsException("credenciales inválidas");
		assertInstanceOf(DomainException.class, ex);
		assertInstanceOf(RuntimeException.class, ex);
		assertEquals("credenciales inválidas", ex.getMessage());
	}

	@Test
	@DisplayName("ProfileAlreadyExistsException es un DomainException")
	void profileAlreadyExistsExceptionIsDomainException() {
		ProfileAlreadyExistsException ex = new ProfileAlreadyExistsException("perfil ya existe");
		assertInstanceOf(DomainException.class, ex);
		assertInstanceOf(RuntimeException.class, ex);
		assertEquals("perfil ya existe", ex.getMessage());
	}

	@Test
	@DisplayName("las excepciones admiten causa")
	void exceptionsAcceptCause() {
		RuntimeException cause = new RuntimeException("causa raíz");
		DomainException ex = new DomainException("envuelto", cause);
		assertEquals(cause, ex.getCause());
		assertTrue(ex.getMessage().contains("envuelto"));
	}
}
