package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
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

import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.CredentialOrmEntity;

/**
 * Entidad ORM de la tabla {@code person}.
 *
 * <p>La clave primaria es {@code id} (serial). El campo {@code uuid} es el
 * identificador de dominio expuesto al exterior y se mantiene inmutable tras
 * la creación.</p>
 */
@Entity
@Table(name = "person")
@Getter
@Setter
@FieldDefaults(makeFinal = false, level = AccessLevel.PRIVATE)
@EqualsAndHashCode(of = "personCode")
@ToString(exclude = "credential")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PersonOrmEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false, updatable = false)
	private Long id;

	@Column(name = "personCode", nullable = false, unique = true, updatable = false)
	private UUID personCode;

	@Column(name = "first_name", nullable = false)
	private String firstName;

	@Column(name = "last_name", nullable = false)
	private String lastName;

	@Column(name = "email", nullable = false, unique = true)
	private String email;

	@Column(name = "birth_date")
	private LocalDate birthDate;

	@Column(name = "photo")
	private String photo;

	@Column(name = "availability_state", nullable = false)
	private String availabilityState;

	@OneToOne(mappedBy = "person")
	private CredentialOrmEntity credential;

	public PersonOrmEntity(
		UUID personCode,
		String firstName,
		String lastName,
		String email,
		LocalDate birthDate,
		String photo,
		String availabilityState
	) {
		this.personCode = personCode != null ? personCode : UUID.randomUUID();
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.birthDate = birthDate;
		this.photo = photo;
		this.availabilityState = availabilityState;
	}
}
