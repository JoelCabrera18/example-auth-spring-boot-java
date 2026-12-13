package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidRefreshTokenException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.RefreshTokenRequiredException;

@DisplayName("RefreshToken")
class RefreshTokenTest {

	private static final int MIN_LENGTH = 32;
	private static final String VALID_TOKEN = "aBcDeFgHiJkLmNoPqRsTuVwXyZ0123456789";

	@Nested
	@DisplayName("of")
	class Of {

		@Test
		@DisplayName("acepta un refresh token opaco válido sin espacios")
		void acceptsValidOpaqueToken() {
			RefreshToken token = RefreshToken.of(VALID_TOKEN);

			assertThat(token.value()).isEqualTo(VALID_TOKEN);
		}

		@Test
		@DisplayName("acepta token de exactamente 32 caracteres")
		void acceptsMinLength() {
			String thirtyTwoChars = "a".repeat(MIN_LENGTH);
			RefreshToken token = RefreshToken.of(thirtyTwoChars);

			assertThat(token.value()).isEqualTo(thirtyTwoChars);
		}

		@Test
		@DisplayName("rechaza valor nulo")
		void rejectsNull() {
			assertThatThrownBy(() -> RefreshToken.of(null))
				.isInstanceOf(RefreshTokenRequiredException.class)
				.hasMessage("El refresh token no puede ser nulo ni vacío");
		}

		@Test
		@DisplayName("rechaza valor en blanco")
		void rejectsBlank() {
			assertThatThrownBy(() -> RefreshToken.of("   "))
				.isInstanceOf(RefreshTokenRequiredException.class)
				.hasMessage("El refresh token no puede ser nulo ni vacío");
		}

		@Test
		@DisplayName("rechaza token menor a 32 caracteres")
		void rejectsUnderMinLength() {
			String tooShort = "a".repeat(MIN_LENGTH - 1);

			assertThatThrownBy(() -> RefreshToken.of(tooShort))
				.isInstanceOf(InvalidRefreshTokenException.class)
				.hasMessage("El refresh token debe tener al menos " + MIN_LENGTH + " caracteres sin espacios");
		}

		@Test
		@DisplayName("rechaza token con espacios")
		void rejectsTokenWithSpaces() {
			String withSpace = "a".repeat(MIN_LENGTH - 1) + " b";

			assertThatThrownBy(() -> RefreshToken.of(withSpace))
				.isInstanceOf(InvalidRefreshTokenException.class)
				.hasMessage("El refresh token debe tener al menos " + MIN_LENGTH + " caracteres sin espacios");
		}
	}

	@Nested
	@DisplayName("toString")
	class ToString {

		@Test
		@DisplayName("enmascara el valor y no expone el refresh token")
		void masksValue() {
			RefreshToken token = RefreshToken.of(VALID_TOKEN);

			assertThat(token.toString()).isEqualTo("RefreshToken[****]");
			assertThat(token.toString()).doesNotContain(VALID_TOKEN);
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos refresh tokens iguales son iguales")
		void sameValueAreEqual() {
			RefreshToken first = RefreshToken.of(VALID_TOKEN);
			RefreshToken second = RefreshToken.of(VALID_TOKEN);

			assertThat(first).isEqualTo(second);
		}

		@Test
		@DisplayName("refresh tokens distintos son diferentes")
		void differentValuesAreNotEqual() {
			RefreshToken first = RefreshToken.of(VALID_TOKEN);
			RefreshToken second = RefreshToken.of("zYxWvUtSrQpOnMlKjIhGfEdCbA9876543210");

			assertThat(first).isNotEqualTo(second);
		}
	}
}
