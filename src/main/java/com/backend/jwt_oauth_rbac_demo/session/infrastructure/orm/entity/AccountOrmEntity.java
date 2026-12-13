package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity;

import java.time.Instant;
import java.util.UUID;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.OneToMany;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;

/**
 * Entidad ORM de la tabla {@code account}.
 *
 * <p>La clave primaria es {@code id} (serial). El campo {@code uuid} es el
 * identificador de dominio. Tiene una relación uno a uno con {@link PersonOrmEntity}
 * y uno a muchos con {@link SessionOrmEntity}.</p>
 */
@Entity
@Table(name = "account")
@Getter
@Setter
@FieldDefaults(makeFinal = false, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "uuid")
@ToString(exclude = { "person", "sessions" })
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountOrmEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false, updatable = false)
	private Long id;

	@Column(name = "code", nullable = false, unique = true, updatable = false)
	private UUID code;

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

	@OneToOne
	@JoinColumn(name = "person_id", nullable = false, unique = true)
	private PersonOrmEntity person;

	@OneToMany(mappedBy = "account")
	private List<SessionOrmEntity> sessions;

	public AccountOrmEntity(
		UUID code,
		String email,
		String passwordHash,
		AuthenticationType authenticationType,
		boolean enabled,
		Instant lastAuthenticatedAt,
		PersonOrmEntity person
	) {
		this.code = code != null ? code : UUID.randomUUID();
		this.email = email;
		this.passwordHash = passwordHash;
		this.authenticationType = authenticationType;
		this.enabled = enabled;
		this.lastAuthenticatedAt = lastAuthenticatedAt;
		this.person = person;
	}
}
