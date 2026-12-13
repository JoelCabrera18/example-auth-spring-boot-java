package com.backend.jwt_oauth_rbac_demo.session.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessTokenClaims;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

@DisplayName("AccessTokenPortImpl")
class AccessTokenPortImplTest {

	private static final String SECRET = "clave-secreta-de-prueba-que-es-bastante-larga-para-hmac-sha256";
	private static final long EXPIRATION_MS = 3600000; // 1 hora

	private final AccessTokenPortImpl port = new AccessTokenPortImpl(SECRET, EXPIRATION_MS);

	private static final Code SUBJECT = Code.of("11111111-1111-1111-1111-111111111111");
	private static final Code SESSION_CODE = Code.of("22222222-2222-2222-2222-222222222222");
	private static final Code TOKEN_ID = Code.of("33333333-3333-4333-8333-333333333333");

	@Nested
	@DisplayName("issue")
	class Issue {

		@Test
		@DisplayName("genera un access token con valor JWT no vacío")
		void generatesAccessTokenWithNonEmptyJwtValue() {
			AccessTokenClaims claims = new AccessTokenClaims(
				SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL,
				Instant.parse("2026-12-13T10:00:00Z"),
				Instant.parse("2026-12-13T11:00:00Z")
			);

			AccessToken token = port.issue(claims);

			assertThat(token.value()).isNotNull();
			assertThat(token.value()).isNotEmpty();
			assertThat(token.sessionCode()).isEqualTo(SESSION_CODE);
			assertThat(token.issuedAt()).isNotNull();
			assertThat(token.expiresAt()).isNotNull();
			assertThat(token.expiresAt()).isAfter(token.issuedAt());
		}

		@Test
		@DisplayName("genera un JWT con tres partes separadas por puntos (header.payload.signature)")
		void generatesJwtWithThreeParts() {
			AccessTokenClaims claims = new AccessTokenClaims(
				SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL,
				Instant.parse("2026-12-13T10:00:00Z"),
				Instant.parse("2026-12-13T11:00:00Z")
			);

			AccessToken token = port.issue(claims);

			assertThat(token.value()).isNotNull();
			assertThat(token.value()).isNotEmpty();
			assertThat(token.value().split("\\.")).hasSize(3);
		}

		@Test
		@DisplayName("el payload del JWT contiene los claims esperados (decodificado Base64)")
		void jwtPayloadContainsExpectedClaims() {
			AccessTokenClaims claims = new AccessTokenClaims(
				SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL,
				Instant.parse("2026-12-13T10:00:00Z"),
				Instant.parse("2026-12-13T11:00:00Z")
			);

			AccessToken token = port.issue(claims);

			String[] parts = token.value().split("\\.");
			assertThat(parts).hasSize(3);

			String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
			assertThat(payloadJson).contains(SUBJECT.value());
			assertThat(payloadJson).contains(SESSION_CODE.value());
			assertThat(payloadJson).contains(AuthenticationType.LOCAL.name());
		}

		@Test
		@DisplayName("genera tokens distintos para claims distintos")
		void generatesDifferentTokensForDifferentClaims() {
			AccessTokenClaims claims1 = new AccessTokenClaims(
				SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL,
				Instant.parse("2026-12-13T10:00:00Z"),
				Instant.parse("2026-12-13T11:00:00Z")
			);

			AccessTokenClaims claims2 = new AccessTokenClaims(
				Code.of("44444444-4444-4444-8444-444444444444"),
				Code.of("55555555-5555-4555-8555-555555555555"),
				Code.of("66666666-6666-4666-8666-666666666666"),
				AuthenticationType.GOOGLE,
				Instant.parse("2026-12-13T10:00:00Z"),
				Instant.parse("2026-12-13T11:00:00Z")
			);

			AccessToken token1 = port.issue(claims1);
			AccessToken token2 = port.issue(claims2);

			assertThat(token1.value()).isNotEqualTo(token2.value());
			assertThat(token1.tokenId()).isNotEqualTo(token2.tokenId());
			assertThat(token1.sessionCode()).isNotEqualTo(token2.sessionCode());
		}

		@Test
		@DisplayName("el access token expira después de emitirse")
		void accessTokenExpiresAfterIssuedAt() {
			AccessTokenClaims claims = new AccessTokenClaims(
				SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL,
				Instant.parse("2026-12-13T10:00:00Z"),
				Instant.parse("2026-12-13T11:00:00Z")
			);

			AccessToken token = port.issue(claims);

			assertThat(token.expiresAt()).isAfter(token.issuedAt());
		}

		@Test
		@DisplayName("el access token usa los tiempos proporcionados en las claims")
		void usesProvidedTimes() {
			Instant now = Instant.now();
			AccessTokenClaims claims = new AccessTokenClaims(
				SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL,
				now,
				now.plusMillis(EXPIRATION_MS)
			);

			AccessToken token = port.issue(claims);

			assertThat(token.expiresAt()).isEqualTo(claims.expiresAt());
			assertThat(token.issuedAt()).isEqualTo(claims.issuedAt());
			assertThat(token.expiresAt()).isAfter(token.issuedAt());
		}
	}
}
