package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidCodeException;

@DisplayName("Code")
class CodeTest {

	private static final String VALID_UUID = "c9a1f2b3-4d5e-6f7a-8b9c-0d1e2f3a4b5c";

	@Nested
	@DisplayName("of")
	class Of {

		@Test
		@DisplayName("acepta un UUID válido y lo devuelve sin espacios")
		void acceptsValidUuid() {
			Code code = Code.of(VALID_UUID);

			assertThat(code.value()).isEqualTo(VALID_UUID);
		}

		@Test
		@DisplayName("acepta UUID con espacios alrededor y los recorta")
		void trimsSurroundingSpaces() {
			Code code = Code.of("  " + VALID_UUID + "  ");

			assertThat(code.value()).isEqualTo(VALID_UUID);
		}

		@Test
		@DisplayName("rechaza valor nulo")
		void rejectsNull() {
			assertThatThrownBy(() -> Code.of(null))
				.isInstanceOf(CodeRequiredException.class)
				.hasMessage("El code no puede ser nulo ni vacío");
		}

		@Test
		@DisplayName("rechaza valor en blanco")
		void rejectsBlank() {
			assertThatThrownBy(() -> Code.of("   "))
				.isInstanceOf(CodeRequiredException.class)
				.hasMessage("El code no puede ser nulo ni vacío");
		}

		@Test
		@DisplayName("rechaza UUID inválido")
		void rejectsInvalidUuid() {
			assertThatThrownBy(() -> Code.of("not-a-uuid"))
				.isInstanceOf(InvalidCodeException.class)
				.hasMessage("El code debe ser un UUID válido");
		}
	}

	@Nested
	@DisplayName("generate")
	class Generate {

		@Test
		@DisplayName("genera un UUID válido y no vacío")
		void generatesValidUuid() {
			Code code = Code.generate();

			assertThat(code.value()).isNotBlank();
			assertThat(Code.of(code.value())).isNotNull();
		}

		@Test
		@DisplayName("genera valores diferentes en llamadas sucesivas")
		void generatesDifferentValues() {
			Code first = Code.generate();
			Code second = Code.generate();

			assertThat(first).isNotEqualTo(second);
		}
	}

	@Nested
	@DisplayName("toString")
	class ToString {

		@Test
		@DisplayName("devuelve el valor del UUID")
		void returnsValue() {
			Code code = Code.of(VALID_UUID);

			assertThat(code.toString()).isEqualTo(VALID_UUID);
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos codes con el mismo UUID son iguales")
		void sameValueAreEqual() {
			Code first = Code.of(VALID_UUID);
			Code second = Code.of(VALID_UUID);

			assertThat(first).isEqualTo(second);
			assertThat(first.hashCode()).isEqualTo(second.hashCode());
		}

		@Test
		@DisplayName("dos codes con distinto UUID son diferentes")
		void differentValuesAreNotEqual() {
			Code first = Code.of(VALID_UUID);
			Code second = Code.of("a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d");

			assertThat(first).isNotEqualTo(second);
		}
	}
}
