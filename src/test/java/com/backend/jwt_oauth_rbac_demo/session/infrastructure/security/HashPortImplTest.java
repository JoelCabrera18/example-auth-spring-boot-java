package com.backend.jwt_oauth_rbac_demo.session.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("HashPortImpl")
class HashPortImplTest {

	private final HashPortImpl hashPort = new HashPortImpl();

	@Nested
	@DisplayName("hash")
	class Hash {

		@Test
		@DisplayName("genera un hash no vacío para texto plano válido")
		void generatesHashForValidPlainText() {
			String hash = hashPort.hash("mi-contrasena-secreta");

			assertThat(hash).isNotNull();
			assertThat(hash).isNotEmpty();
			assertThat(hash).isNotEqualTo("mi-contrasena-secreta");
		}

		@Test
		@DisplayName("genera hashes distintos para el mismo texto en llamadas distintas")
		void generatesDifferentHashesForSamePlainText() {
			String hash1 = hashPort.hash("misma-contrasena");
			String hash2 = hashPort.hash("misma-contrasena");

			assertThat(hash1).isNotEqualTo(hash2);
		}

		@Test
		@DisplayName("genera hashes distintos para textos distintos")
		void generatesDifferentHashesForDifferentPlainTexts() {
			String hash1 = hashPort.hash("contrasena-uno");
			String hash2 = hashPort.hash("contrasena-dos");

			assertThat(hash1).isNotEqualTo(hash2);
		}
	}

	@Nested
	@DisplayName("matches")
	class Matches {

		@Test
		@DisplayName("devuelve true cuando el texto plano coincide con el hash")
		void returnsTrueWhenPlainTextMatchesHash() {
			String hash = hashPort.hash("mi-contrasena-secreta");

			assertThat(hashPort.matches("mi-contrasena-secreta", hash)).isTrue();
		}

		@Test
		@DisplayName("devuelve false cuando el texto plano no coincide con el hash")
		void returnsFalseWhenPlainTextDoesNotMatchHash() {
			String hash = hashPort.hash("mi-contrasena-secreta");

			assertThat(hashPort.matches("otra-contrasena", hash)).isFalse();
		}

		@Test
		@DisplayName("devuelve false cuando el hash es nulo")
		void returnsFalseWhenHashIsNull() {
			assertThat(hashPort.matches("cualquier-texto", null)).isFalse();
		}

		@Test
		@DisplayName("devuelve false cuando el texto plano es nulo")
		void returnsFalseWhenPlainTextIsNull() {
			String hash = hashPort.hash("mi-contrasena-secreta");

			assertThat(hashPort.matches(null, hash)).isFalse();
		}
	}
}
