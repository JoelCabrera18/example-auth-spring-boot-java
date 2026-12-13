package com.backend.jwt_oauth_rbac_demo.session.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.AuthenticationTypeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.CodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.InvalidAccessTokenException;

@DisplayName("AccessTokenClaims")
class AccessTokenClaimsTest {

	private static final Code SUBJECT = Code.of("11111111-1111-1111-1111-111111111111");
	private static final Code SESSION_CODE = Code.of("22222222-2222-2222-2222-222222222222");
	private static final Code TOKEN_ID = Code.of("33333333-3333-3333-3333-333333333333");
	private static final Instant ISSUED_AT = Instant.parse("2026-12-13T10:00:00Z");
	private static final Instant EXPIRES_AT = Instant.parse("2026-12-13T11:00:00Z");

	@Nested
	@DisplayName("constructor")
	class Constructor {

		@Test
		@DisplayName("acepta claims válidos")
		void acceptsValidClaims() {
			AccessTokenClaims claims = new AccessTokenClaims(SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL, ISSUED_AT, EXPIRES_AT);

			assertThat(claims.subject()).isEqualTo(SUBJECT);
			assertThat(claims.sessionCode()).isEqualTo(SESSION_CODE);
			assertThat(claims.tokenId()).isEqualTo(TOKEN_ID);
			assertThat(claims.authenticationType()).isEqualTo(AuthenticationType.LOCAL);
			assertThat(claims.issuedAt()).isEqualTo(ISSUED_AT);
			assertThat(claims.expiresAt()).isEqualTo(EXPIRES_AT);
		}

		@Test
		@DisplayName("rechaza subject nulo")
		void rejectsNullSubject() {
			assertThatThrownBy(() -> new AccessTokenClaims(null, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL, ISSUED_AT, EXPIRES_AT))
				.isInstanceOf(CodeRequiredException.class);
		}

		@Test
		@DisplayName("rechaza sessionCode nulo")
		void rejectsNullSessionCode() {
			assertThatThrownBy(() -> new AccessTokenClaims(SUBJECT, null, TOKEN_ID,
				AuthenticationType.LOCAL, ISSUED_AT, EXPIRES_AT))
				.isInstanceOf(CodeRequiredException.class);
		}

		@Test
		@DisplayName("rechaza tokenId nulo")
		void rejectsNullTokenId() {
			assertThatThrownBy(() -> new AccessTokenClaims(SUBJECT, SESSION_CODE, null,
				AuthenticationType.LOCAL, ISSUED_AT, EXPIRES_AT))
				.isInstanceOf(CodeRequiredException.class);
		}

		@Test
		@DisplayName("rechaza authenticationType nulo")
		void rejectsNullAuthenticationType() {
			assertThatThrownBy(() -> new AccessTokenClaims(SUBJECT, SESSION_CODE, TOKEN_ID,
				null, ISSUED_AT, EXPIRES_AT))
				.isInstanceOf(AuthenticationTypeRequiredException.class);
		}

		@Test
		@DisplayName("rechaza issuedAt o expiresAt nulos")
		void rejectsNullDates() {
			assertThatThrownBy(() -> new AccessTokenClaims(SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL, null, EXPIRES_AT))
				.isInstanceOf(InvalidAccessTokenException.class);
			assertThatThrownBy(() -> new AccessTokenClaims(SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL, ISSUED_AT, null))
				.isInstanceOf(InvalidAccessTokenException.class);
		}

		@Test
		@DisplayName("rechaza expiresAt no posterior a issuedAt")
		void rejectsExpiresAtNotAfterIssuedAt() {
			Instant sameInstant = Instant.parse("2026-12-13T10:00:00Z");

			assertThatThrownBy(() -> new AccessTokenClaims(SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL, sameInstant, sameInstant))
				.isInstanceOf(InvalidAccessTokenException.class);
		}
	}

	@Nested
	@DisplayName("equals / hashCode")
	class Equality {

		@Test
		@DisplayName("dos claims iguales son iguales")
		void sameValueAreEqual() {
			AccessTokenClaims first = new AccessTokenClaims(SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL, ISSUED_AT, EXPIRES_AT);
			AccessTokenClaims second = new AccessTokenClaims(SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL, ISSUED_AT, EXPIRES_AT);

			assertThat(first).isEqualTo(second);
		}

		@Test
		@DisplayName("claims distintos son diferentes")
		void differentValuesAreNotEqual() {
			AccessTokenClaims first = new AccessTokenClaims(SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.LOCAL, ISSUED_AT, EXPIRES_AT);
			AccessTokenClaims second = new AccessTokenClaims(SUBJECT, SESSION_CODE, TOKEN_ID,
				AuthenticationType.GOOGLE, ISSUED_AT, EXPIRES_AT);

			assertThat(first).isNotEqualTo(second);
		}
	}
}
