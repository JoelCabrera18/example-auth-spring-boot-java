package com.backend.jwt_oauth_rbac_demo.auth.domain.valueobject;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.CodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.auth.domain.exception.InvalidCodeException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Code value object")
class CodeTest {

	@Test
	@DisplayName("debe crear un code válido a partir de un UUID")
	void shouldCreateValidCodeFromUuid() {
		String uuid = UUID.randomUUID().toString();
		Code code = Code.of(uuid);
		assertEquals(uuid, code.value());
	}

	@Test
	@DisplayName("debe rechazar code nulo")
	void shouldRejectNullCode() {
		assertThrows(CodeRequiredException.class, () -> Code.of(null));
	}

	@Test
	@DisplayName("debe rechazar code en blanco")
	void shouldRejectBlankCode() {
		assertThrows(CodeRequiredException.class, () -> Code.of("   "));
	}

	@Test
	@DisplayName("debe rechazar code vacío")
	void shouldRejectEmptyCode() {
		assertThrows(CodeRequiredException.class, () -> Code.of(""));
	}

	@Test
	@DisplayName("debe rechazar code que no es un UUID válido")
	void shouldRejectInvalidUuid() {
		assertThrows(InvalidCodeException.class, () -> Code.of("no-es-un-uuid"));
	}

	@Test
	@DisplayName("debe rechazar code con formato inválido")
	void shouldRejectInvalidFormat() {
		assertThrows(InvalidCodeException.class, () -> Code.of("12345"));
	}

	@Test
	@DisplayName("debe ser inmutable")
	void shouldBeImmutable() {
		String uuid = UUID.randomUUID().toString();
		Code code = Code.of(uuid);
		assertEquals(uuid, code.value());
	}

	@Test
	@DisplayName("debe implementar equals para valores iguales")
	void shouldImplementEqualsForEqualValues() {
		String uuid = UUID.randomUUID().toString();
		assertEquals(Code.of(uuid), Code.of(uuid));
	}

	@Test
	@DisplayName("debe implementar equals para valores diferentes")
	void shouldImplementEqualsForDifferentValues() {
		assertNotEquals(Code.of(UUID.randomUUID().toString()), Code.of(UUID.randomUUID().toString()));
	}

	@Test
	@DisplayName("debe implementar hashCode consistente con equals")
	void shouldImplementHashCodeConsistentWithEquals() {
		String uuid = UUID.randomUUID().toString();
		Code c1 = Code.of(uuid);
		Code c2 = Code.of(uuid);
		assertEquals(c1.hashCode(), c2.hashCode());
	}

	@Test
	@DisplayName("debe implementar toString con el valor del code")
	void shouldImplementToStringWithCodeValue() {
		String uuid = UUID.randomUUID().toString();
		Code code = Code.of(uuid);
		assertEquals(uuid, code.toString());
	}
}
