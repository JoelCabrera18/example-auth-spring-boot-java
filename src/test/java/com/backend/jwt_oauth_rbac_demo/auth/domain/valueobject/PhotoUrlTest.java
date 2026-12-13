package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("PhotoUrl value object")
class PhotoUrlTest {

	@Test
	@DisplayName("debe aceptar PhotoUrl nulo (opcional)")
	void shouldAcceptNullPhotoUrl() {
		PhotoUrl photoUrl = PhotoUrl.of(null);
		assertNull(photoUrl.value());
	}

	@Test
	@DisplayName("debe crear una PhotoUrl válida")
	void shouldCreateValidPhotoUrl() {
		PhotoUrl photoUrl = PhotoUrl.of("https://ejemplo.com/foto.jpg");
		assertEquals("https://ejemplo.com/foto.jpg", photoUrl.value());
	}

	@Test
	@DisplayName("debe rechazar PhotoUrl en blanco")
	void shouldRejectBlankPhotoUrl() {
		assertThrows(IllegalArgumentException.class, () -> PhotoUrl.of("   "));
	}

	@Test
	@DisplayName("debe rechazar PhotoUrl vacío")
	void shouldRejectEmptyPhotoUrl() {
		assertThrows(IllegalArgumentException.class, () -> PhotoUrl.of(""));
	}

	@Test
	@DisplayName("debe rechazar PhotoUrl con formato inválido")
	void shouldRejectInvalidPhotoUrl() {
		assertThrows(IllegalArgumentException.class, () -> PhotoUrl.of("no-es-una-url"));
	}

	@Test
	@DisplayName("debe ser inmutable")
	void shouldBeImmutable() {
		PhotoUrl photoUrl = PhotoUrl.of("https://ejemplo.com/foto.jpg");
		assertEquals("https://ejemplo.com/foto.jpg", photoUrl.value());
	}

	@Test
	@DisplayName("debe implementar equals para valores iguales")
	void shouldImplementEqualsForEqualValues() {
		assertEquals(PhotoUrl.of("https://ejemplo.com/foto.jpg"), PhotoUrl.of("https://ejemplo.com/foto.jpg"));
	}

	@Test
	@DisplayName("debe implementar equals para valores diferentes")
	void shouldImplementEqualsForDifferentValues() {
		assertNotEquals(PhotoUrl.of("https://ejemplo.com/a.jpg"), PhotoUrl.of("https://ejemplo.com/b.jpg"));
	}

	@Test
	@DisplayName("debe considerar dos nulos como iguales")
	void shouldConsiderTwoNullsAsEqual() {
		assertEquals(PhotoUrl.of(null), PhotoUrl.of(null));
	}

	@Test
	@DisplayName("debe implementar hashCode consistente con equals")
	void shouldImplementHashCodeConsistentWithEquals() {
		PhotoUrl p1 = PhotoUrl.of("https://ejemplo.com/foto.jpg");
		PhotoUrl p2 = PhotoUrl.of("https://ejemplo.com/foto.jpg");
		assertEquals(p1.hashCode(), p2.hashCode());
	}

	@Test
	@DisplayName("debe implementar toString con el valor de la URL")
	void shouldImplementToStringWithUrlValue() {
		PhotoUrl photoUrl = PhotoUrl.of("https://ejemplo.com/foto.jpg");
		assertEquals("https://ejemplo.com/foto.jpg", photoUrl.toString());
	}
}
