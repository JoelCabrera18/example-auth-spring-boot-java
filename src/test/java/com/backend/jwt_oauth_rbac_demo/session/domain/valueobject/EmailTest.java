package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.EmailRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidEmailException;

@DisplayName("Email")
class EmailTest {

	@Nested
	@DisplayName("of")
	class Of {

		@Test
		@DisplayName("acepta un correo válido y lo normaliza a minúsculas")
		void acceptsValidEmailAndNormalizesToLowercase() {
			Email email = Email.of("Usuario@Ejemplo.COM");

			assertThat(email.value()).isEqualTo("usuario@ejemplo.com");
		}

		@Test
		@DisplayName("acepta correo con espacios alrededor y los recorta")
		void trimsSurroundingSpaces() {
			Email email = Email.of("  usuario@ejemplo.com  ");

			assertThat(email.value()).isEqualTo("usuario@ejemplo.com");
		}

		@Test
		@DisplayName("rechaza valor nulo")
		void rejectsNull() {
			assertThatThrownBy(() -> Email.of(null))
				.isInstanceOf(EmailRequiredException.class)
				.hasMessage("El correo no puede ser nulo ni vacío");
		}

		@Test
		@DisplayName("rechaza valor en blanco")
		void rejectsBlank() {
			assertThatThrownBy(() -> Email.of("   "))
				.isInstanceOf(EmailRequiredException.class)
				.hasMessage("El correo no puede ser nulo ni vacío");
		}

		@Test
		@DisplayName("rechaza formato de correo inválido")
		void rejectsInvalidFormat() {
			assertThatThrownBy(() -> Email.of("correo-invalido"))
				.isInstanceOf(InvalidEmailException.class)
				.hasMessage("El correo no tiene un formato válido");
		}
	}

	@Nested
	@DisplayName("toString")
	class ToString {

		@Test
		@DisplayName("devuelve el valor normalizado")
		void returnsValue() {
			Email email = Email.of("Usuario@Ejemplo.com");

			assertThat(email.toString()).isEqualTo("usuario@ejemplo.com");
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos emails iguales son iguales")
		void sameValueAreEqual() {
			Email first = Email.of("usuario@ejemplo.com");
			Email second = Email.of("usuario@ejemplo.com");

			assertThat(first).isEqualTo(second);
		}

		@Test
		@DisplayName("emails distintos son diferentes")
		void differentValuesAreNotEqual() {
			Email first = Email.of("usuario@ejemplo.com");
			Email second = Email.of("otro@ejemplo.com");

			assertThat(first).isNotEqualTo(second);
		}
	}
}
