package com.backend.jwt_oauth_rbac_demo.auth.domain.enumeration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Role enum")
class RoleTest {

	@Test
	@DisplayName("debe contener USER")
	void shouldContainUser() {
		assertEquals("USER", Role.USER.name());
	}

	@Test
	@DisplayName("debe contener ADMIN")
	void shouldContainAdmin() {
		assertEquals("ADMIN", Role.ADMIN.name());
	}

	@Test
	@DisplayName("debe tener exactamente dos valores")
	void shouldHaveExactlyTwoValues() {
		assertEquals(2, Role.values().length);
	}

	@Test
	@DisplayName("debe parsear por nombre")
	void shouldParseByName() {
		assertEquals(Role.USER, Role.valueOf("USER"));
		assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
	}

	@Test
	@DisplayName("debe lanzar excepción para nombre inválido")
	void shouldThrowForInvalidName() {
		assertThrows(IllegalArgumentException.class, () -> Role.valueOf("SUPER_ADMIN"));
	}
}
