package com.backend.jwt_oauth_rbac_demo.session.domain.entity;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

/**
 * Agregado Session: autoridad del backend sobre el acceso autenticado.
 *
 * Referencias por identidad: guarda personId y credentialId, no los objetos
 * Person ni Credential. Nunca persiste el refresh token en texto plano, solo
 * su hash, ni el valor firmado del access token, solo sus metadatos.
 */
@Getter
@FieldDefaults(makeFinal = false, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "sessionCode")
@ToString(exclude = { "domainEvents", "refreshTokenHash" })
public class Session {

	Long sessionId;
	Code sessionCode;
	Long personId;
	Long credentialId;
	AuthenticationType authenticationType;
	SessionStatus status;
	RefreshTokenHash refreshTokenHash;
	Code accessTokenId;
	Instant accessTokenIssuedAt;
	Instant accessTokenExpiresAt;
	Instant createdAt;
	Instant updatedAt;
	Instant expiresAt;
	Instant revokedAt;

	private final List<Object> domainEvents = new ArrayList<>();

	private Session(
		Long sessionId,
		Code sessionCode,
		Long personId,
		Long credentialId,
		AuthenticationType authenticationType,
		SessionStatus status,
		RefreshTokenHash refreshTokenHash,
		Code accessTokenId,
		Instant accessTokenIssuedAt,
		Instant accessTokenExpiresAt,
		Instant createdAt,
		Instant updatedAt,
		Instant expiresAt,
		Instant revokedAt
	) {
		if (sessionCode == null) {
			throw new SessionCodeRequiredException("El código de la sesión no puede ser nulo");
		}
		if (personId == null) {
			throw new SessionPersonRequiredException("La sesión requiere el identificador de la persona");
		}
		if (credentialId == null) {
			throw new SessionCredentialRequiredException("La sesión requiere el identificador de la credencial");
		}
		if (authenticationType == null) {
			throw new SessionAuthenticationTypeRequiredException("El tipo de autenticación de la sesión no puede ser nulo");
		}
		if (status == null) {
			throw new SessionStatusRequiredException("El estado de la sesión no puede ser nulo");
		}
		if (createdAt == null || expiresAt == null) {
			throw new SessionInvalidExpirationException("Las fechas de creación y expiración de la sesión son obligatorias");
		}
		if (!expiresAt.isAfter(createdAt)) {
			throw new SessionInvalidExpirationException("La sesión debe expirar después de su creación");
		}
		if (status == SessionStatus.REVOKED && revokedAt == null) {
			throw new SessionInvalidStateException("Una sesión revocada requiere la fecha de revocación");
		}
		if (status != SessionStatus.REVOKED && revokedAt != null) {
			throw new SessionInvalidStateException("Solo una sesión revocada puede tener fecha de revocación");
		}
		this.sessionId = sessionId;
		this.sessionCode = sessionCode;
		this.personId = personId;
		this.credentialId = credentialId;
		this.authenticationType = authenticationType;
		this.status = status;
		this.refreshTokenHash = refreshTokenHash;
		this.accessTokenId = accessTokenId;
		this.accessTokenIssuedAt = accessTokenIssuedAt;
		this.accessTokenExpiresAt = accessTokenExpiresAt;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt != null ? updatedAt : createdAt;
		this.expiresAt = expiresAt;
		this.revokedAt = revokedAt;
	}

	/**
	 * Inicia una sesión nueva en estado ACTIVE y sin tokens vinculados.
	 * Los tokens se vinculan con bindTokens cuando se emiten.
	 */
	public static Session start(
		Code sessionCode,
		Long personId,
		Long credentialId,
		AuthenticationType authenticationType,
		Instant createdAt,
		Instant expiresAt
	) {
		Session session = new Session(
			null, sessionCode, personId, credentialId, authenticationType, SessionStatus.ACTIVE,
			null, null, null, null, createdAt, createdAt, expiresAt, null
		);
		session.domainEvents.add(new SessionStartedEvent(sessionCode.value(), personId, credentialId, authenticationType));
		return session;
	}

	/**
	 * Reconstruye una sesión existente desde la persistencia. No emite eventos.
	 */
	public static Session reconstitute(
		Long sessionId,
		Code sessionCode,
		Long personId,
		Long credentialId,
		AuthenticationType authenticationType,
		SessionStatus status,
		RefreshTokenHash refreshTokenHash,
		Code accessTokenId,
		Instant accessTokenIssuedAt,
		Instant accessTokenExpiresAt,
		Instant createdAt,
		Instant updatedAt,
		Instant expiresAt,
		Instant revokedAt
	) {
		if (sessionId == null) {
			throw new SessionIdRequiredException("El id de la sesión es obligatorio al reconstituir desde la base de datos");
		}
		return new Session(
			sessionId, sessionCode, personId, credentialId, authenticationType, status,
			refreshTokenHash, accessTokenId, accessTokenIssuedAt, accessTokenExpiresAt,
			createdAt, updatedAt, expiresAt, revokedAt
		);
	}

	/**
	 * Vincula por primera vez los tokens de la sesión: metadatos del access
	 * token vigente y hash del refresh token.
	 */
	public void bindTokens(AccessToken accessToken, RefreshTokenHash refreshTokenHash) {
		requireActive();
		if (this.refreshTokenHash != null) {
			throw new SessionTokensAlreadyBoundException("La sesión ya tiene tokens vinculados; use rotateAccessToken o rotateRefreshToken");
		}
		if (refreshTokenHash == null) {
			throw new RefreshTokenHashRequiredException("El hash del refresh token no puede ser nulo");
		}
		applyAccessToken(accessToken);
		this.refreshTokenHash = refreshTokenHash;
		this.updatedAt = accessToken.issuedAt();
		this.domainEvents.add(new SessionTokensIssuedEvent(this.sessionCode.value(), this.accessTokenId.value()));
	}

	/**
	 * Rota el access token vigente. El token anterior queda invalidado: solo el
	 * accessTokenId almacenado es aceptado por la validación de sesión.
	 */
	public void rotateAccessToken(AccessToken accessToken) {
		requireActive();
		requireTokensBound();
		applyAccessToken(accessToken);
		this.updatedAt = accessToken.issuedAt();
		this.domainEvents.add(new SessionAccessTokenRotatedEvent(this.sessionCode.value(), this.accessTokenId.value()));
	}

	/**
	 * Rota el hash del refresh token vigente.
	 */
	public void rotateRefreshToken(RefreshTokenHash refreshTokenHash) {
		requireActive();
		requireTokensBound();
		if (refreshTokenHash == null) {
			throw new RefreshTokenHashRequiredException("El hash del refresh token no puede ser nulo");
		}
		this.refreshTokenHash = refreshTokenHash;
		this.updatedAt = Instant.now();
		this.domainEvents.add(new SessionRefreshTokenRotatedEvent(this.sessionCode.value()));
	}

	/**
	 * Comprueba si el refresh token presentado corresponde al hash almacenado.
	 */
	public boolean verifyRefreshToken(RefreshToken refreshToken, HashPort hashPort) {
		if (this.refreshTokenHash == null || refreshToken == null || hashPort == null) {
			return false;
		}
		return hashPort.matches(refreshToken.value(), this.refreshTokenHash.value());
	}

	public boolean isActiveAt(Instant at) {
		return this.status.isActive() && at != null && at.isBefore(this.expiresAt);
	}

	/**
	 * Indica si el access token identificado por accessTokenId es el vigente
	 * de una sesión utilizable en el instante dado.
	 */
	public boolean isCurrentAccessToken(Code accessTokenId, Instant at) {
		return isActiveAt(at) && this.accessTokenId != null && this.accessTokenId.equals(accessTokenId);
	}

	/**
	 * Calcula la expiración de un access token emitido en el instante dado con
	 * el TTL indicado, sin superar la expiración de la sesión.
	 */
	public Instant accessTokenExpiresAt(Instant issuedAt, Duration ttl) {
		if (issuedAt == null || ttl == null) {
			throw new SessionInvalidExpirationException("La emisión y el TTL del access token son obligatorios");
		}
		Instant candidate = issuedAt.plus(ttl);
		Instant bounded = candidate.isAfter(this.expiresAt) ? this.expiresAt : candidate;
		if (!bounded.isAfter(issuedAt)) {
			throw new SessionNotActiveException(
				"La sesión " + this.sessionCode.value() + " está por expirar; no se puede emitir un access token"
			);
		}
		return bounded;
	}

	public void revoke(Instant revokedAt) {
		requireActive();
		if (revokedAt == null) {
			throw new SessionInvalidStateException("La fecha de revocación es obligatoria");
		}
		this.status = SessionStatus.REVOKED;
		this.revokedAt = revokedAt;
		this.updatedAt = revokedAt;
		this.domainEvents.add(new SessionRevokedEvent(this.sessionCode.value(), revokedAt));
	}

	public void expire(Instant expiredAt) {
		requireActive();
		if (expiredAt == null) {
			throw new SessionInvalidStateException("La fecha de expiración es obligatoria");
		}
		this.status = SessionStatus.EXPIRED;
		this.updatedAt = expiredAt;
		this.domainEvents.add(new SessionExpiredEvent(this.sessionCode.value(), expiredAt));
	}

	public List<Object> domainEvents() {
		return List.copyOf(this.domainEvents);
	}

	public void clearDomainEvents() {
		this.domainEvents.clear();
	}

	/**
	 * Proyección plana para los adaptadores. No incluye el hash del refresh
	 * token ni el valor del access token.
	 */
	public Map<String, Object> toPrimitives() {
		Map<String, Object> primitives = new HashMap<>();
		primitives.put("sessionId", this.sessionId);
		primitives.put("sessionCode", this.sessionCode.value());
		primitives.put("personId", this.personId);
		primitives.put("credentialId", this.credentialId);
		primitives.put("authenticationType", this.authenticationType.name());
		primitives.put("status", this.status.name());
		primitives.put("accessTokenId", this.accessTokenId != null ? this.accessTokenId.value() : null);
		primitives.put("accessTokenIssuedAt", this.accessTokenIssuedAt != null ? this.accessTokenIssuedAt.toString() : null);
		primitives.put("accessTokenExpiresAt", this.accessTokenExpiresAt != null ? this.accessTokenExpiresAt.toString() : null);
		primitives.put("createdAt", this.createdAt.toString());
		primitives.put("updatedAt", this.updatedAt.toString());
		primitives.put("expiresAt", this.expiresAt.toString());
		primitives.put("revokedAt", this.revokedAt != null ? this.revokedAt.toString() : null);
		return primitives;
	}

	private void applyAccessToken(AccessToken accessToken) {
		if (accessToken == null) {
			throw new AccessTokenRequiredException("El access token no puede ser nulo");
		}
		if (!this.sessionCode.equals(accessToken.sessionCode())) {
			throw new SessionInvalidStateException("El access token pertenece a otra sesión");
		}
		if (accessToken.expiresAt().isAfter(this.expiresAt)) {
			throw new SessionInvalidExpirationException("El access token no puede expirar después que la sesión");
		}
		this.accessTokenId = accessToken.tokenId();
		this.accessTokenIssuedAt = accessToken.issuedAt();
		this.accessTokenExpiresAt = accessToken.expiresAt();
	}

	private void requireActive() {
		if (!this.status.isActive()) {
			throw new SessionNotActiveException("La sesión " + this.sessionCode.value() + " no está activa (estado actual: " + this.status + ")");
		}
	}

	private void requireTokensBound() {
		if (this.refreshTokenHash == null) {
			throw new SessionTokensRequiredException("La sesión todavía no tiene tokens vinculados");
		}
	}
}
