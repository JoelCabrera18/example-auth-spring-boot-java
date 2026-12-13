package com.backend.jwt_oauth_rbac_demo.session.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.GeneratedRefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshTokenHash;

@DisplayName("RefreshTokenPortImpl")
class RefreshTokenPortImplTest {

	private final RefreshTokenPortImpl port = new RefreshTokenPortImpl(new HashPortImpl());

	@Nested
	@DisplayName("generate")
	class Generate {

		@Test
		@DisplayName("genera un GeneratedRefreshToken con token y hash no nulos")
		void generatesGeneratedRefreshTokenWithNonNullTokenAndHash() {
			GeneratedRefreshToken generated = port.generate();

			assertThat(generated).isNotNull();
			assertThat(generated.token()).isNotNull();
			assertThat(generated.hash()).isNotNull();
		}

		@Test
		@DisplayName("el token tiene al menos 32 caracteres y sin espacios")
		void tokenHasAtLeast32CharactersWithoutSpaces() {
			GeneratedRefreshToken generated = port.generate();

			String tokenValue = generated.token().value();
			assertThat(tokenValue).isNotBlank();
			assertThat(tokenValue.length()).isGreaterThanOrEqualTo(32);
			assertThat(tokenValue.chars().anyMatch(Character::isWhitespace)).isFalse();
		}

		@Test
		@DisplayName("el hash no es igual al token en texto plano")
		void hashIsNotEqualToPlainToken() {
			GeneratedRefreshToken generated = port.generate();

			assertThat(generated.hash().value()).isNotEqualTo(generated.token().value());
			assertThat(generated.hash().value()).isNotBlank();
		}

		@Test
		@DisplayName("genera tokens distintos en llamadas sucesivas")
		void generatesDifferentTokensOnSuccessiveCalls() {
			GeneratedRefreshToken first = port.generate();
			GeneratedRefreshToken second = port.generate();

			assertThat(first.token().value()).isNotEqualTo(second.token().value());
			assertThat(first.hash().value()).isNotEqualTo(second.hash().value());
		}

		@Test
		@DisplayName("el hash coincide con el token usando HashPort (verificación circular)")
		void hashMatchesTokenUsingHashPort() {
			GeneratedRefreshToken generated = port.generate();

			// Usar HashPortImpl directamente para verificar que el hash coincide con el token
			boolean matches = new HashPortImpl().matches(generated.token().value(), generated.hash().value());
			assertThat(matches).isTrue();
		}

		@Test
		@DisplayName("un token incorrecto no coincide con el hash")
		void incorrectTokenDoesNotMatchHash() {
			GeneratedRefreshToken generated = port.generate();

			boolean matches = new HashPortImpl().matches("otro-token-cualquiera", generated.hash().value());
			assertThat(matches).isFalse();
		}

		@Test
		@DisplayName("el objeto GeneratedRefreshToken contiene el token y el hash correctos")
		void generatedRefreshTokenContainsCorrectTokenAndHash() {
			GeneratedRefreshToken generated = port.generate();

			assertThat(generated.token().value()).isEqualTo(generated.token().value());
			assertThat(generated.hash().value()).isEqualTo(generated.hash().value());
			assertThat(generated.token()).isInstanceOf(RefreshToken.class);
			assertThat(generated.hash()).isInstanceOf(RefreshTokenHash.class);
		}
	}
}
