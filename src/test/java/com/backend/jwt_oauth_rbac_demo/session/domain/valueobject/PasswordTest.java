package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PasswordRequiredException;

@DisplayName("Password")
class PasswordTest {

	@Nested
	@DisplayName("of")
	class Of {

		@Test
		@DisplayName("acepta una contraseña en texto plano")
		void acceptsPlainText() {
			Password password = Password.of("Str0ng!P@ssw0rd");

			assertThat(password.value()).isEqualTo("Str0ng!P@ssw0rd");
		}

		@Test
		@DisplayName("rechaza valor nulo")
		void rejectsNull() {
			assertThatThrownBy(() -> Password.of(null))
				.isInstanceOf(PasswordRequiredException.class)
				.hasMessage("La contraseña no puede ser nula ni vacía");
		}

		@Test
		@DisplayName("rechaza valor en blanco")
		void rejectsBlank() {
			assertThatThrownBy(() -> Password.of("   "))
				.isInstanceOf(PasswordRequiredException.class)
				.hasMessage("La contraseña no puede ser nula ni vacía");
		}
	}

	@Nested
	@DisplayName("toString")
	class ToString {

		@Test
		@DisplayName("enmascara el valor y no expone la contraseña")
		void masksValue() {
			Password password = Password.of("mi-contrasena-secreta");

			assertThat(password.toString()).isEqualTo("Password[****]");
			assertThat(password.toString()).doesNotContain("mi-contrasena-secreta");
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos passwords iguales son iguales")
		void sameValueAreEqual() {
			Password first = Password.of("abc123");
			Password second = Password.of("abc123");

			assertThat(first).isEqualTo(second);
		}

		@Test
		@DisplayName("passwords distintas son diferentes")
		void differentValuesAreNotEqual() {
			Password first = Password.of("abc123");
			Password second = Password.of("def456");

			assertThat(first).isNotEqualTo(second);
		}
	}
}
