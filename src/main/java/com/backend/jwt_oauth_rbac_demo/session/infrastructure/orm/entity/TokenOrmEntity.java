package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

/**
 * Entidad ORM de la tabla {@code token}.
 *
 * <p>La clave primaria es {@code id} (serial). El campo {@code uuid} es el
 * identificador de dominio. Pertenece a una {@link SessionOrmEntity}.</p>
 *
 * <p>Almacena tanto access tokens como refresh tokens, diferenciados por
 * {@code tokenType} ("ACCESS" o "REFRESH").</p>
 */
@Entity
@Table(name = "token")
@Getter
@Setter
@FieldDefaults(makeFinal = false, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "uuid")
@ToString(exclude = "session")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TokenOrmEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false, updatable = false)
	private Long id;

	@Column(name = "code", nullable = false, unique = true, updatable = false)
	private UUID code;

	@Column(name = "token_type", nullable = false)
	private String tokenType; // "ACCESS" o "REFRESH"

	@Column(name = "token_value", nullable = false)
	private String tokenValue; // valor del token o su hash, según el tipo

	@Column(name = "expires_at", nullable = false)
	private Instant expiresAt;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@ManyToOne
	@JoinColumn(name = "session_id", nullable = false)
	private SessionOrmEntity session;

	public TokenOrmEntity(
		UUID code,
		String tokenType,
		String tokenValue,
		Instant expiresAt,
		Instant createdAt,
		SessionOrmEntity session
	) {
		this.code = code != null ? code : UUID.randomUUID();
		this.tokenType = tokenType;
		this.tokenValue = tokenValue;
		this.expiresAt = expiresAt;
		this.createdAt = createdAt != null ? createdAt : Instant.now();
		this.session = session;
	}
}
