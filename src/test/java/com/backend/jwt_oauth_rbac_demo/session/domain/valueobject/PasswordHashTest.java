package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PasswordHashRequiredException;

@DisplayName("PasswordHash")
class PasswordHashTest {

	@Nested
	@DisplayName("of")
	class Of {

		@Test
		@DisplayName("acepta un hash de contraseña")
		void acceptsHash() {
			PasswordHash hash = PasswordHash.of("$2a$10$N9qo8uLOickgx2ZMRZoMye");

			assertThat(hash.value()).isEqualTo("$2a$10$N9qo8uLOickgx2ZMRZoMye");
		}

		@Test
		@DisplayName("rechaza valor nulo")
		void rejectsNull() {
			assertThatThrownBy(() -> PasswordHash.of(null))
				.isInstanceOf(PasswordHashRequiredException.class)
				.hasMessage("El hash de contraseña no puede ser nulo ni vacío");
		}

		@Test
		@DisplayName("rechaza valor en blanco")
		void rejectsBlank() {
			assertThatThrownBy(() -> PasswordHash.of("   "))
				.isInstanceOf(PasswordHashRequiredException.class)
				.hasMessage("El hash de contraseña no puede ser nulo ni vacío");
		}
	}

	@Nested
	@DisplayName("toString")
	class ToString {

		@Test
		@DisplayName("enmascara el valor y no expone el hash")
		void masksValue() {
			PasswordHash hash = PasswordHash.of("$2a$10$N9qo8uLOickgx2ZMRZoMye");

			assertThat(hash.toString()).isEqualTo("PasswordHash[****]");
			assertThat(hash.toString()).doesNotContain("$2a$10$N9qo8uLOickgx2ZMRZoMye");
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos hashes iguales son iguales")
		void sameValueAreEqual() {
			PasswordHash first = PasswordHash.of("hash-abc");
			PasswordHash second = PasswordHash.of("hash-abc");

			assertThat(first).isEqualTo(second);
		}

		@Test
		@DisplayName("hashes distintos son diferentes")
		void differentValuesAreNotEqual() {
			PasswordHash first = PasswordHash.of("hash-abc");
			PasswordHash second = PasswordHash.of("hash-def");

			assertThat(first).isNotEqualTo(second);
		}
	}
}
