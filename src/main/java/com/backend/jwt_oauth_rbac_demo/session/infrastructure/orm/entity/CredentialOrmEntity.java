package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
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

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.PersonOrmEntity;

/**
 * Entidad ORM de la tabla {@code credential}.
 *
 * <p>La clave primaria es {@code id} (serial). El campo {@code credentialCode}
 * es el identificador de dominio expuesto al exterior y se mantiene inmutable
 * tras la creación.</p>
 */
@Entity
@Table(name = "credential")
@Getter
@Setter
@FieldDefaults(makeFinal = false, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "credentialCode")
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CredentialOrmEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false, updatable = false)
	private Long id;

	@Column(name = "credentialCode", nullable = false, unique = true, updatable = false)
	private UUID credentialCode;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "person_id", nullable = false)
	private PersonOrmEntity person;

	@Column(name = "email", nullable = false, unique = true)
	private String email;

	@Column(name = "password_hash")
	private String passwordHash;

	@Column(name = "authentication_type", nullable = false)
	private AuthenticationType authenticationType;

	@Column(name = "enabled", nullable = false)
	private boolean enabled;

	@Column(name = "last_authenticated_at")
	private Instant lastAuthenticatedAt;

	public CredentialOrmEntity(
		UUID credentialCode,
		String email,
		String passwordHash,
		AuthenticationType authenticationType,
		boolean enabled,
		Instant lastAuthenticatedAt,
		PersonOrmEntity person
	) {
		this.credentialCode = credentialCode != null ? credentialCode : UUID.randomUUID();
		this.person = person;
		this.email = email;
		this.passwordHash = passwordHash;
		this.authenticationType = authenticationType;
		this.enabled = enabled;
		this.lastAuthenticatedAt = lastAuthenticatedAt;
	}
}
