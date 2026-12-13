package com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("AuthenticationType enum")
class AuthenticationTypeTest {

	@Test
	@DisplayName("debe contener LOCAL")
	void shouldContainLocal() {
		assertEquals("LOCAL", AuthenticationType.LOCAL.name());
	}

	@Test
	@DisplayName("debe contener GOOGLE")
	void shouldContainGoogle() {
		assertEquals("GOOGLE", AuthenticationType.GOOGLE.name());
	}

	@Test
	@DisplayName("debe contener MICROSOFT")
	void shouldContainMicrosoft() {
		assertEquals("MICROSOFT", AuthenticationType.MICROSOFT.name());
	}

	@Test
	@DisplayName("debe tener exactamente tres valores")
	void shouldHaveExactlyThreeValues() {
		assertEquals(3, AuthenticationType.values().length);
	}

	@Test
	@DisplayName("debe parsear por nombre")
	void shouldParseByName() {
		assertEquals(AuthenticationType.LOCAL, AuthenticationType.valueOf("LOCAL"));
		assertEquals(AuthenticationType.GOOGLE, AuthenticationType.valueOf("GOOGLE"));
		assertEquals(AuthenticationType.MICROSOFT, AuthenticationType.valueOf("MICROSOFT"));
	}

	@Test
	@DisplayName("debe lanzar excepción para nombre inválido")
	void shouldThrowForInvalidName() {
		assertThrows(IllegalArgumentException.class, () -> AuthenticationType.valueOf("FACEBOOK"));
	}
}
