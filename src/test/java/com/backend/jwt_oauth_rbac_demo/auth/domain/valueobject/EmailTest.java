package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@DisplayName("Email value object")
class EmailTest {

	@Test
	@DisplayName("debe crear un email válido")
	void shouldCreateValidEmail() {
		Email email = Email.of("usuario@ejemplo.com");
		assertEquals("usuario@ejemplo.com", email.value());
	}

	@Test
	@DisplayName("debe rechazar email nulo")
	void shouldRejectNullEmail() {
		assertThrows(IllegalArgumentException.class, () -> Email.of(null));
	}

	@Test
	@DisplayName("debe rechazar email en blanco")
	void shouldRejectBlankEmail() {
		assertThrows(IllegalArgumentException.class, () -> Email.of("   "));
	}

	@Test
	@DisplayName("debe rechazar email vacío")
	void shouldRejectEmptyEmail() {
		assertThrows(IllegalArgumentException.class, () -> Email.of(""));
	}

	@Test
	@DisplayName("debe rechazar email sin arroba")
	void shouldRejectEmailWithoutAtSign() {
		assertThrows(IllegalArgumentException.class, () -> Email.of("usuarioejemplo.com"));
	}

	@Test
	@DisplayName("debe rechazar email con parte local vacía")
	void shouldRejectEmailWithEmptyLocalPart() {
		assertThrows(IllegalArgumentException.class, () -> Email.of("@ejemplo.com"));
	}

	@Test
	@DisplayName("debe rechazar email con dominio vacío")
	void shouldRejectEmailWithEmptyDomain() {
		assertThrows(IllegalArgumentException.class, () -> Email.of("usuario@"));
	}

	@Test
	@DisplayName("debe normalizar eliminando espacios alrededor")
	void shouldNormalizeTrimmingSpaces() {
		Email email = Email.of("  usuario@ejemplo.com  ");
		assertEquals("usuario@ejemplo.com", email.value());
	}

	@Test
	@DisplayName("debe ser inmutable")
	void shouldBeImmutable() {
		Email email = Email.of("usuario@ejemplo.com");
		assertEquals("usuario@ejemplo.com", email.value());
	}

	@Test
	@DisplayName("debe implementar equals para valores iguales")
	void shouldImplementEqualsForEqualValues() {
		assertEquals(Email.of("usuario@ejemplo.com"), Email.of("usuario@ejemplo.com"));
	}

	@Test
	@DisplayName("debe implementar equals para valores diferentes")
	void shouldImplementEqualsForDifferentValues() {
		assertNotEquals(Email.of("usuario@ejemplo.com"), Email.of("otro@ejemplo.com"));
	}

	@Test
	@DisplayName("debe implementar hashCode consistente con equals")
	void shouldImplementHashCodeConsistentWithEquals() {
		Email e1 = Email.of("usuario@ejemplo.com");
		Email e2 = Email.of("usuario@ejemplo.com");
		assertEquals(e1.hashCode(), e2.hashCode());
	}

	@Test
	@DisplayName("debe implementar toString con el valor del email")
	void shouldImplementToStringWithEmailValue() {
		Email email = Email.of("usuario@ejemplo.com");
		assertEquals("usuario@ejemplo.com", email.toString());
	}
}
