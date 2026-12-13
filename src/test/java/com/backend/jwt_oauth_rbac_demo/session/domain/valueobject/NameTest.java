package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidNameException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.NameRequiredException;

@DisplayName("Name")
class NameTest {

	private static final int MAX_LENGTH = 100;

	@Nested
	@DisplayName("of")
	class Of {

		@Test
		@DisplayName("acepta un nombre válido y lo recorta")
		void acceptsValidNameAndTrims() {
			Name name = Name.of("  Joel  ");

			assertThat(name.value()).isEqualTo("Joel");
		}

		@Test
		@DisplayName("acepta un nombre de exactamente 100 caracteres")
		void acceptsMaxLength() {
			String hundredChars = "a".repeat(MAX_LENGTH);
			Name name = Name.of(hundredChars);

			assertThat(name.value()).isEqualTo(hundredChars);
		}

		@Test
		@DisplayName("rechaza valor nulo")
		void rejectsNull() {
			assertThatThrownBy(() -> Name.of(null))
				.isInstanceOf(NameRequiredException.class)
				.hasMessage("El nombre no puede ser nulo ni vacío");
		}

		@Test
		@DisplayName("rechaza valor en blanco")
		void rejectsBlank() {
			assertThatThrownBy(() -> Name.of("   "))
				.isInstanceOf(NameRequiredException.class)
				.hasMessage("El nombre no puede ser nulo ni vacío");
		}

		@Test
		@DisplayName("rechaza nombre mayor a 100 caracteres")
		void rejectsOverMaxLength() {
			String tooLong = "a".repeat(MAX_LENGTH + 1);

			assertThatThrownBy(() -> Name.of(tooLong))
				.isInstanceOf(InvalidNameException.class)
				.hasMessage("El nombre no puede superar " + MAX_LENGTH + " caracteres");
		}
	}

	@Nested
	@DisplayName("toString")
	class ToString {

		@Test
		@DisplayName("devuelve el valor recortado")
		void returnsValue() {
			Name name = Name.of("  María García  ");

			assertThat(name.toString()).isEqualTo("María García");
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos nombres iguales son iguales")
		void sameValueAreEqual() {
			Name first = Name.of("Joel");
			Name second = Name.of("Joel");

			assertThat(first).isEqualTo(second);
		}

		@Test
		@DisplayName("nombres distintos son diferentes")
		void differentValuesAreNotEqual() {
			Name first = Name.of("Joel");
			Name second = Name.of("María");

			assertThat(first).isNotEqualTo(second);
		}
	}
}
