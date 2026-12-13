package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.RefreshTokenHashRequiredException;

@DisplayName("RefreshTokenHash")
class RefreshTokenHashTest {

	@Nested
	@DisplayName("of")
	class Of {

		@Test
		@DisplayName("acepta un hash de refresh token")
		void acceptsHash() {
			RefreshTokenHash hash = RefreshTokenHash.of("sha256:abcd1234efgh5678");

			assertThat(hash.value()).isEqualTo("sha256:abcd1234efgh5678");
		}

		@Test
		@DisplayName("rechaza valor nulo")
		void rejectsNull() {
			assertThatThrownBy(() -> RefreshTokenHash.of(null))
				.isInstanceOf(RefreshTokenHashRequiredException.class)
				.hasMessage("El hash del refresh token no puede ser nulo ni vacío");
		}

		@Test
		@DisplayName("rechaza valor en blanco")
		void rejectsBlank() {
			assertThatThrownBy(() -> RefreshTokenHash.of("   "))
				.isInstanceOf(RefreshTokenHashRequiredException.class)
				.hasMessage("El hash del refresh token no puede ser nulo ni vacío");
		}
	}

	@Nested
	@DisplayName("toString")
	class ToString {

		@Test
		@DisplayName("enmascara el valor y no expone el hash")
		void masksValue() {
			RefreshTokenHash hash = RefreshTokenHash.of("sha256:abcd1234efgh5678");

			assertThat(hash.toString()).isEqualTo("RefreshTokenHash[****]");
			assertThat(hash.toString()).doesNotContain("sha256:abcd1234efgh5678");
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos hashes iguales son iguales")
		void sameValueAreEqual() {
			RefreshTokenHash first = RefreshTokenHash.of("hash-abc");
			RefreshTokenHash second = RefreshTokenHash.of("hash-abc");

			assertThat(first).isEqualTo(second);
		}

		@Test
		@DisplayName("hashes distintos son diferentes")
		void differentValuesAreNotEqual() {
			RefreshTokenHash first = RefreshTokenHash.of("hash-abc");
			RefreshTokenHash second = RefreshTokenHash.of("hash-def");

			assertThat(first).isNotEqualTo(second);
		}
	}
}
