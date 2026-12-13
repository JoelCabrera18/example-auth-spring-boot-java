package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.RefreshTokenHashRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.RefreshTokenRequiredException;

@DisplayName("GeneratedRefreshToken")
class GeneratedRefreshTokenTest {

	private static final RefreshToken TOKEN = RefreshToken.of("aBcDeFgHiJkLmNoPqRsTuVwXyZ0123456789");
	private static final RefreshTokenHash HASH = RefreshTokenHash.of("sha256:abcd1234efgh5678");

	@Nested
	@DisplayName("constructor")
	class Constructor {

		@Test
		@DisplayName("acepta un par token + hash válido")
		void acceptsValidPair() {
			GeneratedRefreshToken pair = new GeneratedRefreshToken(TOKEN, HASH);

			assertThat(pair.token()).isEqualTo(TOKEN);
			assertThat(pair.hash()).isEqualTo(HASH);
		}

		@Test
		@DisplayName("rechaza token nulo")
		void rejectsNullToken() {
			assertThatThrownBy(() -> new GeneratedRefreshToken(null, HASH))
				.isInstanceOf(RefreshTokenRequiredException.class)
				.hasMessage("El refresh token no puede ser nulo");
		}

		@Test
		@DisplayName("rechaza hash nulo")
		void rejectsNullHash() {
			assertThatThrownBy(() -> new GeneratedRefreshToken(TOKEN, null))
				.isInstanceOf(RefreshTokenHashRequiredException.class)
				.hasMessage("El hash del refresh token no puede ser nulo");
		}
	}

	@Nested
	@DisplayName("toString")
	class ToString {

		@Test
		@DisplayName("enmascara el valor y no expone el token")
		void masksValue() {
			GeneratedRefreshToken pair = new GeneratedRefreshToken(TOKEN, HASH);

			assertThat(pair.toString()).isEqualTo("GeneratedRefreshToken[****]");
			assertThat(pair.toString()).doesNotContain(TOKEN.value());
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos pares iguales son iguales")
		void sameValueAreEqual() {
			GeneratedRefreshToken first = new GeneratedRefreshToken(TOKEN, HASH);
			GeneratedRefreshToken second = new GeneratedRefreshToken(TOKEN, HASH);

			assertThat(first).isEqualTo(second);
		}

		@Test
		@DisplayName("pares distintos son diferentes")
		void differentValuesAreNotEqual() {
			GeneratedRefreshToken first = new GeneratedRefreshToken(TOKEN, HASH);
			GeneratedRefreshToken second = new GeneratedRefreshToken(
				RefreshToken.of("zYxWvUtSrQpOnMlKjIhGfEdCbA9876543210"), HASH);

			assertThat(first).isNotEqualTo(second);
		}
	}
}
