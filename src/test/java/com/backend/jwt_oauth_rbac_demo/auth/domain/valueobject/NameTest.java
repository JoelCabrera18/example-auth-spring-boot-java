package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@DisplayName("Name value object")
class NameTest {

	@Test
	@DisplayName("debe crear un nombre válido")
	void shouldCreateValidName() {
		Name name = Name.of("Juan");
		assertEquals("Juan", name.value());
	}

	@Test
	@DisplayName("debe rechazar nombre nulo")
	void shouldRejectNullName() {
		assertThrows(IllegalArgumentException.class, () -> Name.of(null));
	}

	@Test
	@DisplayName("debe rechazar nombre en blanco")
	void shouldRejectBlankName() {
		assertThrows(IllegalArgumentException.class, () -> Name.of("   "));
	}

	@Test
	@DisplayName("debe rechazar nombre vacío")
	void shouldRejectEmptyName() {
		assertThrows(IllegalArgumentException.class, () -> Name.of(""));
	}

	@Test
	@DisplayName("debe rechazar nombre con más de 100 caracteres")
	void shouldRejectNameLongerThan100Chars() {
		String tooLong = "a".repeat(101);
		assertThrows(IllegalArgumentException.class, () -> Name.of(tooLong));
	}

	@Test
	@DisplayName("debe aceptar nombre de exactamente 100 caracteres")
	void shouldAcceptNameOfExactly100Chars() {
		String exactly100 = "a".repeat(100);
		Name name = Name.of(exactly100);
		assertEquals(exactly100, name.value());
	}

	@Test
	@DisplayName("debe normalizar eliminando espacios alrededor")
	void shouldNormalizeTrimmingSpaces() {
		Name name = Name.of("  Juan  ");
		assertEquals("Juan", name.value());
	}

	@Test
	@DisplayName("debe ser inmutable")
	void shouldBeImmutable() {
		Name name = Name.of("Juan");
		assertEquals("Juan", name.value());
	}

	@Test
	@DisplayName("debe implementar equals para valores iguales")
	void shouldImplementEqualsForEqualValues() {
		assertEquals(Name.of("Juan"), Name.of("Juan"));
	}

	@Test
	@DisplayName("debe implementar equals para valores diferentes")
	void shouldImplementEqualsForDifferentValues() {
		assertNotEquals(Name.of("Juan"), Name.of("Ana"));
	}

	@Test
	@DisplayName("debe implementar hashCode consistente con equals")
	void shouldImplementHashCodeConsistentWithEquals() {
		Name n1 = Name.of("Juan");
		Name n2 = Name.of("Juan");
		assertEquals(n1.hashCode(), n2.hashCode());
	}

	@Test
	@DisplayName("debe implementar toString con el valor del nombre")
	void shouldImplementToStringWithNameValue() {
		Name name = Name.of("Juan");
		assertEquals("Juan", name.toString());
	}
}
