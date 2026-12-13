package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@DisplayName("PasswordHash value object")
class PasswordHashTest {

	@Test
	@DisplayName("debe crear un hash de contraseña válido")
	void shouldCreateValidPasswordHash() {
		PasswordHash hash = PasswordHash.of("$2a$10$abcdefghijklmnopqrstuv");
		assertEquals("$2a$10$abcdefghijklmnopqrstuv", hash.value());
	}

	@Test
	@DisplayName("debe rechazar hash nulo")
	void shouldRejectNullHash() {
		assertThrows(IllegalArgumentException.class, () -> PasswordHash.of(null));
	}

	@Test
	@DisplayName("debe rechazar hash en blanco")
	void shouldRejectBlankHash() {
		assertThrows(IllegalArgumentException.class, () -> PasswordHash.of("   "));
	}

	@Test
	@DisplayName("debe rechazar hash vacío")
	void shouldRejectEmptyHash() {
		assertThrows(IllegalArgumentException.class, () -> PasswordHash.of(""));
	}

	@Test
	@DisplayName("debe ser inmutable")
	void shouldBeImmutable() {
		PasswordHash hash = PasswordHash.of("$2a$10$abcdefghijklmnopqrstuv");
		assertEquals("$2a$10$abcdefghijklmnopqrstuv", hash.value());
	}

	@Test
	@DisplayName("debe implementar equals para valores iguales")
	void shouldImplementEqualsForEqualValues() {
		assertEquals(PasswordHash.of("hash1"), PasswordHash.of("hash1"));
	}

	@Test
	@DisplayName("debe implementar equals para valores diferentes")
	void shouldImplementEqualsForDifferentValues() {
		assertNotEquals(PasswordHash.of("hash1"), PasswordHash.of("hash2"));
	}

	@Test
	@DisplayName("debe implementar hashCode consistente con equals")
	void shouldImplementHashCodeConsistentWithEquals() {
		PasswordHash h1 = PasswordHash.of("hash1");
		PasswordHash h2 = PasswordHash.of("hash1");
		assertEquals(h1.hashCode(), h2.hashCode());
	}

	@Test
	@DisplayName("debe implementar toString con el valor del hash")
	void shouldImplementToStringWithHashValue() {
		PasswordHash hash = PasswordHash.of("$2a$10$abcdefghijklmnopqrstuv");
		assertEquals("$2a$10$abcdefghijklmnopqrstuv", hash.toString());
	}
}
