package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.exception.AccessTokenRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidAccessTokenException;

@DisplayName("AccessToken")
class AccessTokenTest {

	private static final String VALID_VALUE = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjMifQ.signature";
	private static final Code TOKEN_ID = Code.of("11111111-1111-1111-1111-111111111111");
	private static final Code SESSION_CODE = Code.of("22222222-2222-2222-2222-222222222222");
	private static final Instant ISSUED_AT = Instant.parse("2026-12-13T10:00:00Z");
	private static final Instant EXPIRES_AT = Instant.parse("2026-12-13T11:00:00Z");

	@Nested
	@DisplayName("constructor")
	class Constructor {

		@Test
		@DisplayName("acepta un access token válido")
		void acceptsValidToken() {
			AccessToken token = new AccessToken(VALID_VALUE, TOKEN_ID, SESSION_CODE, ISSUED_AT, EXPIRES_AT);

			assertThat(token.value()).isEqualTo(VALID_VALUE);
			assertThat(token.tokenId()).isEqualTo(TOKEN_ID);
			assertThat(token.sessionCode()).isEqualTo(SESSION_CODE);
			assertThat(token.issuedAt()).isEqualTo(ISSUED_AT);
			assertThat(token.expiresAt()).isEqualTo(EXPIRES_AT);
		}

		@Test
		@DisplayName("rechaza valor nulo o en blanco")
		void rejectsNullOrBlankValue() {
			assertThatThrownBy(() -> new AccessToken(null, TOKEN_ID, SESSION_CODE, ISSUED_AT, EXPIRES_AT))
				.isInstanceOf(AccessTokenRequiredException.class);
			assertThatThrownBy(() -> new AccessToken("   ", TOKEN_ID, SESSION_CODE, ISSUED_AT, EXPIRES_AT))
				.isInstanceOf(AccessTokenRequiredException.class);
		}

		@Test
		@DisplayName("rechaza tokenId nulo")
		void rejectsNullTokenId() {
			assertThatThrownBy(() -> new AccessToken(VALID_VALUE, null, SESSION_CODE, ISSUED_AT, EXPIRES_AT))
				.isInstanceOf(CodeRequiredException.class);
		}

		@Test
		@DisplayName("rechaza sessionCode nulo")
		void rejectsNullSessionCode() {
			assertThatThrownBy(() -> new AccessToken(VALID_VALUE, TOKEN_ID, null, ISSUED_AT, EXPIRES_AT))
				.isInstanceOf(CodeRequiredException.class);
		}

		@Test
		@DisplayName("rechaza issuedAt o expiresAt nulos")
		void rejectsNullDates() {
			assertThatThrownBy(() -> new AccessToken(VALID_VALUE, TOKEN_ID, SESSION_CODE, null, EXPIRES_AT))
				.isInstanceOf(InvalidAccessTokenException.class);
			assertThatThrownBy(() -> new AccessToken(VALID_VALUE, TOKEN_ID, SESSION_CODE, ISSUED_AT, null))
				.isInstanceOf(InvalidAccessTokenException.class);
		}

		@Test
		@DisplayName("rechaza expiresAt no posterior a issuedAt")
		void rejectsExpiresAtNotAfterIssuedAt() {
			Instant sameInstant = Instant.parse("2026-12-13T10:00:00Z");

			assertThatThrownBy(() -> new AccessToken(VALID_VALUE, TOKEN_ID, SESSION_CODE, sameInstant, sameInstant))
				.isInstanceOf(InvalidAccessTokenException.class);
		}
	}

	@Nested
	@DisplayName("toString")
	class ToString {

		@Test
		@DisplayName("no expone el valor firmado del JWT")
		void doesNotExposeSignedValue() {
			AccessToken token = new AccessToken(VALID_VALUE, TOKEN_ID, SESSION_CODE, ISSUED_AT, EXPIRES_AT);

			assertThat(token.toString()).doesNotContain(VALID_VALUE);
			assertThat(token.toString()).contains("tokenId=" + TOKEN_ID);
			assertThat(token.toString()).contains("sessionCode=" + SESSION_CODE);
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos access tokens iguales son iguales")
		void sameValueAreEqual() {
			AccessToken first = new AccessToken(VALID_VALUE, TOKEN_ID, SESSION_CODE, ISSUED_AT, EXPIRES_AT);
			AccessToken second = new AccessToken(VALID_VALUE, TOKEN_ID, SESSION_CODE, ISSUED_AT, EXPIRES_AT);

			assertThat(first).isEqualTo(second);
		}

		@Test
		@DisplayName("access tokens distintos son diferentes")
		void differentValuesAreNotEqual() {
			AccessToken first = new AccessToken(VALID_VALUE, TOKEN_ID, SESSION_CODE, ISSUED_AT, EXPIRES_AT);
			AccessToken second = new AccessToken("otro-valor", TOKEN_ID, SESSION_CODE, ISSUED_AT, EXPIRES_AT);

			assertThat(first).isNotEqualTo(second);
		}
	}
}
