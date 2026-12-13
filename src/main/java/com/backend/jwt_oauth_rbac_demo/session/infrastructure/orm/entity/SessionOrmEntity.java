package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.CredentialOrmEntity;

/**
 * Entidad ORM de la tabla {@code session}.
 *
 * <p>La clave primaria es {@code id} (serial). El campo {@code sessionCode} es el
 * identificador de dominio. Pertenece a una {@link CredentialOrmEntity} y puede
 * tener muchos {@link TokenOrmEntity} asociados.</p>
 *
 * <p>Los campos personId y authenticationType se obtienen mediante JOIN con Credential.</p>
 */
@Entity
@Table(name = "session")
@Getter
@Setter
@FieldDefaults(makeFinal = false, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "sessionCode")
@ToString(exclude = { "credential", "tokens" })
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SessionOrmEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false, updatable = false)
	private Long id;

	@Column(name = "sessionCode", nullable = false, unique = true, updatable = false)
	private UUID sessionCode;

	@Column(name = "status", nullable = false)
	private SessionStatus status;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@Column(name = "expires_at", nullable = false)
	private Instant expiresAt;

	@Column(name = "revoked_at")
	private Instant revokedAt;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "credential_id", nullable = false)
	private CredentialOrmEntity credential;

	@Column(name = "refresh_token_hash")
	private String refreshTokenHash;

	@Column(name = "access_token_id")
	private UUID accessTokenId;

	@Column(name = "access_token_issued_at")
	private Instant accessTokenIssuedAt;

	@Column(name = "access_token_expires_at")
	private Instant accessTokenExpiresAt;

	@OneToMany(mappedBy = "session")
	private List<TokenOrmEntity> tokens;

	public SessionOrmEntity(
		UUID sessionCode,
		SessionStatus status,
		Instant createdAt,
		Instant updatedAt,
		Instant expiresAt,
		Instant revokedAt,
		CredentialOrmEntity credential
	) {
		this.sessionCode = sessionCode != null ? sessionCode : UUID.randomUUID();
		this.status = status;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt != null ? updatedAt : createdAt;
		this.expiresAt = expiresAt;
		this.revokedAt = revokedAt;
		this.credential = credential;
	}
}
