package com.backend.jwt_oauth_rbac_demo.session.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.domain.event.SessionAccessTokenRotatedEvent;
import com.backend.jwt_oauth_rbac_demo.session.domain.event.SessionExpiredEvent;
import com.backend.jwt_oauth_rbac_demo.session.domain.event.SessionRefreshTokenRotatedEvent;
import com.backend.jwt_oauth_rbac_demo.session.domain.event.SessionRevokedEvent;
import com.backend.jwt_oauth_rbac_demo.session.domain.event.SessionStartedEvent;
import com.backend.jwt_oauth_rbac_demo.session.domain.event.SessionTokensIssuedEvent;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.AccessTokenRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.RefreshTokenHashRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionAuthenticationTypeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionCodeRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionCredentialRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionIdRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionInvalidExpirationException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionInvalidStateException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionNotActiveException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionPersonRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionStatusRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensAlreadyBoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.SessionTokensRequiredException;
import com.backend.jwt_oauth_rbac_demo.session.domain.port.HashPort;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.AccessToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshToken;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshTokenHash;

@DisplayName("Session")
class SessionTest {

	private static final Code SESSION_CODE = Code.of("11111111-1111-1111-1111-111111111111");
	private static final Long PERSON_ID = 1L;
	private static final Long CREDENTIAL_ID = 2L;
	private static final Instant CREATED_AT = Instant.parse("2026-12-13T10:00:00Z");
	private static final Instant EXPIRES_AT = Instant.parse("2026-12-13T11:00:00Z");
	private static final String VALID_REFRESH_TOKEN = "aBcDeFgHiJkLmNoPqRsTuVwXyZ0123456789";

	private static final HashPort HASH_PORT = new HashPort() {
		@Override
		public String hash(String plainText) {
			return "hash:" + plainText;
		}

		@Override
		public boolean matches(String plainText, String hash) {
			return ("hash:" + plainText).equals(hash);
		}
	};

	private static Session activeSession() {
		return Session.start(SESSION_CODE, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL, CREATED_AT, EXPIRES_AT);
	}

	private static AccessToken accessToken() {
		return new AccessToken(
			"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjMifQ.signature",
			Code.of("22222222-2222-2222-2222-222222222222"),
			SESSION_CODE,
			Instant.parse("2026-12-13T10:00:00Z"),
			Instant.parse("2026-12-13T10:30:00Z")
		);
	}

	@Nested
	@DisplayName("start")
	class Start {

		@Test
		@DisplayName("crea una sesión ACTIVE sin tokens vinculados")
		void createsActiveSessionWithoutTokens() {
			Session session = activeSession();

			assertThat(session.getSessionId()).isNull();
			assertThat(session.getSessionCode()).isEqualTo(SESSION_CODE);
			assertThat(session.getPersonId()).isEqualTo(PERSON_ID);
			assertThat(session.getCredentialId()).isEqualTo(CREDENTIAL_ID);
			assertThat(session.getAuthenticationType()).isEqualTo(AuthenticationType.LOCAL);
			assertThat(session.getStatus()).isEqualTo(SessionStatus.ACTIVE);
			assertThat(session.getRefreshTokenHash()).isNull();
			assertThat(session.getAccessTokenId()).isNull();
			assertThat(session.getCreatedAt()).isEqualTo(CREATED_AT);
			assertThat(session.getUpdatedAt()).isEqualTo(CREATED_AT);
			assertThat(session.getExpiresAt()).isEqualTo(EXPIRES_AT);
			assertThat(session.getRevokedAt()).isNull();
		}

		@Test
		@DisplayName("emite SessionStartedEvent al crear la sesión")
		void emitsSessionStartedEvent() {
			Session session = activeSession();

			List<Object> events = session.domainEvents();
			assertThat(events).hasSize(1);
			assertThat(events.get(0)).isInstanceOf(SessionStartedEvent.class);
		}

		@Test
		@DisplayName("rechaza sessionCode nulo")
		void rejectsNullSessionCode() {
			assertThatThrownBy(() -> Session.start(null, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL, CREATED_AT, EXPIRES_AT))
				.isInstanceOf(SessionCodeRequiredException.class)
				.hasMessage("El código de la sesión no puede ser nulo");
		}

		@Test
		@DisplayName("rechaza personId nulo")
		void rejectsNullPersonId() {
			assertThatThrownBy(() -> Session.start(SESSION_CODE, null, CREDENTIAL_ID, AuthenticationType.LOCAL, CREATED_AT, EXPIRES_AT))
				.isInstanceOf(SessionPersonRequiredException.class)
				.hasMessage("La sesión requiere el identificador de la persona");
		}

		@Test
		@DisplayName("rechaza credentialId nulo")
		void rejectsNullCredentialId() {
			assertThatThrownBy(() -> Session.start(SESSION_CODE, PERSON_ID, null, AuthenticationType.LOCAL, CREATED_AT, EXPIRES_AT))
				.isInstanceOf(SessionCredentialRequiredException.class)
				.hasMessage("La sesión requiere el identificador de la credencial");
		}

		@Test
		@DisplayName("rechaza authenticationType nulo")
		void rejectsNullAuthenticationType() {
			assertThatThrownBy(() -> Session.start(SESSION_CODE, PERSON_ID, CREDENTIAL_ID, null, CREATED_AT, EXPIRES_AT))
				.isInstanceOf(SessionAuthenticationTypeRequiredException.class)
				.hasMessage("El tipo de autenticación de la sesión no puede ser nulo");
		}

		@Test
		@DisplayName("rechaza createdAt o expiresAt nulos")
		void rejectsNullDates() {
			assertThatThrownBy(() -> Session.start(SESSION_CODE, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL, null, EXPIRES_AT))
				.isInstanceOf(SessionInvalidExpirationException.class);
			assertThatThrownBy(() -> Session.start(SESSION_CODE, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL, CREATED_AT, null))
				.isInstanceOf(SessionInvalidExpirationException.class);
		}

		@Test
		@DisplayName("rechaza expiresAt no posterior a createdAt")
		void rejectsExpiresAtNotAfterCreatedAt() {
			Instant sameInstant = Instant.parse("2026-12-13T10:00:00Z");

			assertThatThrownBy(() -> Session.start(SESSION_CODE, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL, sameInstant, sameInstant))
				.isInstanceOf(SessionInvalidExpirationException.class);
		}
	}

	@Nested
	@DisplayName("reconstitute")
	class Reconstitute {

		@Test
		@DisplayName("reconstruye una sesión desde persistencia sin emitir eventos")
		void reconstitutesWithoutEvents() {
			Session session = Session.reconstitute(
				100L, SESSION_CODE, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL,
				SessionStatus.ACTIVE, null, null, null, null, CREATED_AT, CREATED_AT, EXPIRES_AT, null
			);

			assertThat(session.getSessionId()).isEqualTo(100L);
			assertThat(session.getStatus()).isEqualTo(SessionStatus.ACTIVE);
			assertThat(session.domainEvents()).isEmpty();
		}

		@Test
		@DisplayName("rechaza sessionId nulo al reconstituir")
		void rejectsNullSessionId() {
			assertThatThrownBy(() -> Session.reconstitute(
				null, SESSION_CODE, PERSON_ID, CREDENTIAL_ID, AuthenticationType.LOCAL,
				SessionStatus.ACTIVE, null, null, null, null, CREATED_AT, CREATED_AT, EXPIRES_AT, null
			))
				.isInstanceOf(SessionIdRequiredException.class)
				.hasMessage("El id de la sesión es obligatorio al reconstituir desde la base de datos");
		}
	}

	@Nested
	@DisplayName("bindTokens")
	class BindTokens {

		@Test
		@DisplayName("vincula tokens por primera vez en una sesión ACTIVE")
		void bindsTokensFirstTime() {
			Session session = activeSession();
			AccessToken token = accessToken();
			RefreshTokenHash hash = RefreshTokenHash.of("hash:refresh-token");

			session.bindTokens(token, hash);

			assertThat(session.getRefreshTokenHash()).isEqualTo(hash);
			assertThat(session.getAccessTokenId()).isEqualTo(token.tokenId());
			assertThat(session.getAccessTokenIssuedAt()).isEqualTo(token.issuedAt());
			assertThat(session.getAccessTokenExpiresAt()).isEqualTo(token.expiresAt());
			assertThat(session.getUpdatedAt()).isEqualTo(token.issuedAt());

			List<Object> events = session.domainEvents();
			assertThat(events).hasSize(2);
			assertThat(events.get(0)).isInstanceOf(SessionStartedEvent.class);
			assertThat(events.get(1)).isInstanceOf(SessionTokensIssuedEvent.class);
		}

		@Test
		@DisplayName("rechaza vincular tokens cuando ya están vinculados")
		void rejectsTokensAlreadyBound() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));

			assertThatThrownBy(() -> session.bindTokens(accessToken(), RefreshTokenHash.of("hash:another")))
				.isInstanceOf(SessionTokensAlreadyBoundException.class)
				.hasMessage("La sesión ya tiene tokens vinculados; use rotateAccessToken o rotateRefreshToken");
		}

		@Test
		@DisplayName("rechaza vincular tokens en sesión no ACTIVE")
		void rejectsWhenNotActive() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));
			session.revoke(Instant.parse("2026-12-13T12:00:00Z"));

			assertThatThrownBy(() -> session.bindTokens(accessToken(), RefreshTokenHash.of("hash:another")))
				.isInstanceOf(SessionNotActiveException.class);
		}

		@Test
		@DisplayName("rechaza refreshTokenHash nulo")
		void rejectsNullRefreshTokenHash() {
			Session session = activeSession();

			assertThatThrownBy(() -> session.bindTokens(accessToken(), null))
				.isInstanceOf(RefreshTokenHashRequiredException.class)
				.hasMessage("El hash del refresh token no puede ser nulo");
		}

		@Test
		@DisplayName("rechaza access token de otra sesión")
		void rejectsAccessTokenFromAnotherSession() {
			Session session = activeSession();
			AccessToken otherToken = new AccessToken(
				"otro-valor",
				Code.of("33333333-3333-3333-3333-333333333333"),
				Code.of("99999999-9999-9999-9999-999999999999"),
				Instant.parse("2026-12-13T10:00:00Z"),
				Instant.parse("2026-12-13T10:30:00Z")
			);

			assertThatThrownBy(() -> session.bindTokens(otherToken, RefreshTokenHash.of("hash:refresh-token")))
				.isInstanceOf(SessionInvalidStateException.class)
				.hasMessage("El access token pertenece a otra sesión");
		}

		@Test
		@DisplayName("rechaza access token que expira después de la sesión")
		void rejectsAccessTokenExpiringAfterSession() {
			Session session = activeSession();
			AccessToken lateToken = new AccessToken(
				"valor-tarde",
				Code.of("44444444-4444-4444-4444-444444444444"),
				SESSION_CODE,
				Instant.parse("2026-12-13T10:00:00Z"),
				Instant.parse("2026-12-13T12:00:00Z")
			);

			assertThatThrownBy(() -> session.bindTokens(lateToken, RefreshTokenHash.of("hash:refresh-token")))
				.isInstanceOf(SessionInvalidExpirationException.class)
				.hasMessage("El access token no puede expirar después que la sesión");
		}

		@Test
		@DisplayName("rechaza access token nulo")
		void rejectsNullAccessToken() {
			Session session = activeSession();

			assertThatThrownBy(() -> session.bindTokens(null, RefreshTokenHash.of("hash:refresh-token")))
				.isInstanceOf(AccessTokenRequiredException.class)
				.hasMessage("El access token no puede ser nulo");
		}
	}

	@Nested
	@DisplayName("rotateAccessToken")
	class RotateAccessToken {

		@Test
		@DisplayName("rota el access token vigente e invalida el anterior")
		void rotatesAccessToken() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));

			AccessToken newToken = new AccessToken(
				"nuevo-valor",
				Code.of("55555555-5555-5555-5555-555555555555"),
				SESSION_CODE,
				Instant.parse("2026-12-13T10:15:00Z"),
				Instant.parse("2026-12-13T10:45:00Z")
			);

			session.rotateAccessToken(newToken);

			assertThat(session.getAccessTokenId()).isEqualTo(newToken.tokenId());
			assertThat(session.getAccessTokenIssuedAt()).isEqualTo(newToken.issuedAt());
			assertThat(session.getAccessTokenExpiresAt()).isEqualTo(newToken.expiresAt());
			assertThat(session.getUpdatedAt()).isEqualTo(newToken.issuedAt());

			List<Object> events = session.domainEvents();
			assertThat(events).filteredOn(SessionAccessTokenRotatedEvent.class::isInstance).hasSize(1);
		}

		@Test
		@DisplayName("rechaza rotar access token sin tokens vinculados")
		void rejectsWithoutTokensBound() {
			Session session = activeSession();

			assertThatThrownBy(() -> session.rotateAccessToken(accessToken()))
				.isInstanceOf(SessionTokensRequiredException.class)
				.hasMessage("La sesión todavía no tiene tokens vinculados");
		}

		@Test
		@DisplayName("rechaza rotar access token en sesión no ACTIVE")
		void rejectsWhenNotActive() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));
			session.expire(Instant.parse("2026-12-13T12:00:00Z"));

			assertThatThrownBy(() -> session.rotateAccessToken(accessToken()))
				.isInstanceOf(SessionNotActiveException.class);
		}
	}

	@Nested
	@DisplayName("rotateRefreshToken")
	class RotateRefreshToken {

		@Test
		@DisplayName("rota el hash del refresh token vigente")
		void rotatesRefreshTokenHash() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:primero"));

			RefreshTokenHash nuevoHash = RefreshTokenHash.of("hash:segundo");
			Instant antes = Instant.now().minusSeconds(1);

			session.rotateRefreshToken(nuevoHash);

			assertThat(session.getRefreshTokenHash()).isEqualTo(nuevoHash);
			assertThat(session.getUpdatedAt()).isAfterOrEqualTo(antes);
			assertThat(session.domainEvents())
				.filteredOn(SessionRefreshTokenRotatedEvent.class::isInstance)
				.hasSize(1);
		}

		@Test
		@DisplayName("rechaza rotar refresh token sin tokens vinculados")
		void rejectsWithoutTokensBound() {
			Session session = activeSession();

			assertThatThrownBy(() -> session.rotateRefreshToken(RefreshTokenHash.of("hash:algo")))
				.isInstanceOf(SessionTokensRequiredException.class);
		}

		@Test
		@DisplayName("rechaza refreshTokenHash nulo")
		void rejectsNullRefreshTokenHash() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:primero"));

			assertThatThrownBy(() -> session.rotateRefreshToken(null))
				.isInstanceOf(RefreshTokenHashRequiredException.class)
				.hasMessage("El hash del refresh token no puede ser nulo");
		}

		@Test
		@DisplayName("rechaza rotar refresh token en sesión no ACTIVE")
		void rejectsWhenNotActive() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));
			session.revoke(Instant.parse("2026-12-13T12:00:00Z"));

			assertThatThrownBy(() -> session.rotateRefreshToken(RefreshTokenHash.of("hash:otro")))
				.isInstanceOf(SessionNotActiveException.class);
		}
	}

	@Nested
	@DisplayName("verifyRefreshToken")
	class VerifyRefreshToken {

		@Test
		@DisplayName("devuelve true cuando el refresh token coincide con el hash almacenado")
		void returnsTrueWhenTokenMatches() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:" + VALID_REFRESH_TOKEN));

			boolean result = session.verifyRefreshToken(new RefreshToken(VALID_REFRESH_TOKEN), HASH_PORT);

			assertThat(result).isTrue();
		}

		@Test
		@DisplayName("devuelve false cuando el refresh token no coincide")
		void returnsFalseWhenTokenDoesNotMatch() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:" + VALID_REFRESH_TOKEN));

			boolean result = session.verifyRefreshToken(new RefreshToken("zYxWvUtSrQpOnMlKjIhGfEdCbA9876543210"), HASH_PORT);

			assertThat(result).isFalse();
		}

		@Test
		@DisplayName("devuelve false cuando no hay hash almacenado")
		void returnsFalseWhenNoHashStored() {
			Session session = activeSession();

			boolean result = session.verifyRefreshToken(new RefreshToken(VALID_REFRESH_TOKEN), HASH_PORT);

			assertThat(result).isFalse();
		}

		@Test
		@DisplayName("devuelve false cuando refreshToken o hashPort son nulos")
		void returnsFalseWhenArgumentsAreNull() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:" + VALID_REFRESH_TOKEN));

			assertThat(session.verifyRefreshToken(null, HASH_PORT)).isFalse();
			assertThat(session.verifyRefreshToken(new RefreshToken(VALID_REFRESH_TOKEN), null)).isFalse();
		}
	}

	@Nested
	@DisplayName("isActiveAt")
	class IsActiveAt {

		@Test
		@DisplayName("devuelve true cuando la sesión es ACTIVE y el instante es antes de expiración")
		void returnsTrueWhenActiveAndBeforeExpiration() {
			Session session = activeSession();
			Instant antes = Instant.parse("2026-12-13T10:30:00Z");

			assertThat(session.isActiveAt(antes)).isTrue();
		}

		@Test
		@DisplayName("devuelve false cuando el instante es igual o posterior a expiración")
		void returnsFalseWhenAtOrAfterExpiration() {
			Session session = activeSession();

			assertThat(session.isActiveAt(EXPIRES_AT)).isFalse();
			assertThat(session.isActiveAt(Instant.parse("2026-12-13T12:00:00Z"))).isFalse();
		}

		@Test
		@DisplayName("devuelve false cuando el instante es nulo")
		void returnsFalseWhenInstantIsNull() {
			Session session = activeSession();

			assertThat(session.isActiveAt(null)).isFalse();
		}

		@Test
		@DisplayName("devuelve false cuando la sesión no es ACTIVE")
		void returnsFalseWhenNotActive() {
			Session session = activeSession();
			session.revoke(Instant.parse("2026-12-13T12:00:00Z"));

			assertThat(session.isActiveAt(Instant.parse("2026-12-13T10:30:00Z"))).isFalse();
		}
	}

	@Nested
	@DisplayName("isCurrentAccessToken")
	class IsCurrentAccessToken {

		@Test
		@DisplayName("devuelve true cuando el accessTokenId es el vigente y la sesión es usable")
		void returnsTrueForCurrentToken() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));
			Instant antesDeExpiracion = Instant.parse("2026-12-13T10:15:00Z");

			assertThat(session.isCurrentAccessToken(accessToken().tokenId(), antesDeExpiracion)).isTrue();
		}

		@Test
		@DisplayName("devuelve false cuando el accessTokenId no coincide")
		void returnsFalseForDifferentTokenId() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));

			assertThat(session.isCurrentAccessToken(Code.of("99999999-9999-9999-9999-999999999999"), Instant.parse("2026-12-13T10:15:00Z")))
				.isFalse();
		}

		@Test
		@DisplayName("devuelve false cuando no hay accessTokenId vinculado")
		void returnsFalseWhenNoTokenIdBound() {
			Session session = activeSession();

			assertThat(session.isCurrentAccessToken(accessToken().tokenId(), Instant.parse("2026-12-13T10:15:00Z"))).isFalse();
		}

		@Test
		@DisplayName("devuelve false cuando la sesión no es usable en el instante")
		void returnsFalseWhenSessionNotUsable() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));

			assertThat(session.isCurrentAccessToken(accessToken().tokenId(), EXPIRES_AT)).isFalse();
		}
	}

	@Nested
	@DisplayName("revoke")
	class Revoke {

		@Test
		@DisplayName("lleva la sesión a REVOKED y registra revokedAt")
		void revokesActiveSession() {
			Session session = activeSession();
			Instant revokedAt = Instant.parse("2026-12-13T12:00:00Z");

			session.revoke(revokedAt);

			assertThat(session.getStatus()).isEqualTo(SessionStatus.REVOKED);
			assertThat(session.getRevokedAt()).isEqualTo(revokedAt);
			assertThat(session.getUpdatedAt()).isEqualTo(revokedAt);
			assertThat(session.domainEvents())
				.filteredOn(SessionRevokedEvent.class::isInstance)
				.hasSize(1);
		}

		@Test
		@DisplayName("rechaza revocar una sesión ya terminal")
		void rejectsRevokingTerminalSession() {
			Session session = activeSession();
			session.revoke(Instant.parse("2026-12-13T12:00:00Z"));

			assertThatThrownBy(() -> session.revoke(Instant.parse("2026-12-13T13:00:00Z")))
				.isInstanceOf(SessionNotActiveException.class);
		}

		@Test
		@DisplayName("rechaza revokedAt nulo")
		void rejectsNullRevokedAt() {
			Session session = activeSession();

			assertThatThrownBy(() -> session.revoke(null))
				.isInstanceOf(SessionInvalidStateException.class)
				.hasMessage("La fecha de revocación es obligatoria");
		}
	}

	@Nested
	@DisplayName("expire")
	class Expire {

		@Test
		@DisplayName("lleva la sesión a EXPIRED y actualiza updatedAt")
		void expiresActiveSession() {
			Session session = activeSession();
			Instant expiredAt = Instant.parse("2026-12-13T11:00:00Z");

			session.expire(expiredAt);

			assertThat(session.getStatus()).isEqualTo(SessionStatus.EXPIRED);
			assertThat(session.getUpdatedAt()).isEqualTo(expiredAt);
			assertThat(session.domainEvents())
				.filteredOn(SessionExpiredEvent.class::isInstance)
				.hasSize(1);
		}

		@Test
		@DisplayName("rechaza expirar una sesión ya terminal")
		void rejectsExpiringTerminalSession() {
			Session session = activeSession();
			session.expire(Instant.parse("2026-12-13T11:00:00Z"));

			assertThatThrownBy(() -> session.expire(Instant.parse("2026-12-13T12:00:00Z")))
				.isInstanceOf(SessionNotActiveException.class);
		}

		@Test
		@DisplayName("rechaza expiredAt nulo")
		void rejectsNullExpiredAt() {
			Session session = activeSession();

			assertThatThrownBy(() -> session.expire(null))
				.isInstanceOf(SessionInvalidStateException.class)
				.hasMessage("La fecha de expiración es obligatoria");
		}
	}

	@Nested
	@DisplayName("domainEvents / clearDomainEvents")
	class DomainEvents {

		@Test
		@DisplayName("devuelve una copia inmutable de los eventos acumulados")
		void returnsImmutableCopy() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));

			List<Object> events = session.domainEvents();

			assertThat(events).hasSize(2);
			assertThatThrownBy(events::clear).isInstanceOf(java.lang.UnsupportedOperationException.class);
		}

		@Test
		@DisplayName("clearDomainEvents limpia la lista de eventos")
		void clearsEvents() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));

			session.clearDomainEvents();

			assertThat(session.domainEvents()).isEmpty();
		}
	}

	@Nested
	@DisplayName("toPrimitives")
	class ToPrimitives {

		@Test
		@DisplayName("produce una proyección plana sin secretos (ni refreshTokenHash ni valor del access token)")
		void producesPlainProjectionWithoutSecrets() {
			Session session = activeSession();
			session.bindTokens(accessToken(), RefreshTokenHash.of("hash:refresh-token"));

			Map<String, Object> primitives = session.toPrimitives();

			assertThat(primitives.get("sessionCode")).isEqualTo(SESSION_CODE.value());
			assertThat(primitives.get("personId")).isEqualTo(PERSON_ID);
			assertThat(primitives.get("credentialId")).isEqualTo(CREDENTIAL_ID);
			assertThat(primitives.get("authenticationType")).isEqualTo(AuthenticationType.LOCAL.name());
			assertThat(primitives.get("status")).isEqualTo(SessionStatus.ACTIVE.name());
			assertThat(primitives.get("accessTokenId")).isEqualTo(accessToken().tokenId().value());
			assertThat(primitives.get("createdAt")).isEqualTo(CREATED_AT.toString());
			assertThat(primitives.get("expiresAt")).isEqualTo(EXPIRES_AT.toString());
			assertThat(primitives).doesNotContainKey("refreshTokenHash");
		}
	}

	@Nested
	@DisplayName("invariante revokedAt")
	class RevokedAtInvariant {

		@Test
		@DisplayName("revokedAt está presente si y solo si el estado es REVOKED")
		void revokedAtPresentOnlyWhenRevoked() {
			Session active = activeSession();
			assertThat(active.getStatus()).isEqualTo(SessionStatus.ACTIVE);
			assertThat(active.getRevokedAt()).isNull();

			Session revoked = activeSession();
			revoked.revoke(Instant.parse("2026-12-13T12:00:00Z"));
			assertThat(revoked.getStatus()).isEqualTo(SessionStatus.REVOKED);
			assertThat(revoked.getRevokedAt()).isNotNull();

			Session expired = activeSession();
			expired.expire(Instant.parse("2026-12-13T11:00:00Z"));
			assertThat(expired.getStatus()).isEqualTo(SessionStatus.EXPIRED);
			assertThat(expired.getRevokedAt()).isNull();
		}
	}
}
