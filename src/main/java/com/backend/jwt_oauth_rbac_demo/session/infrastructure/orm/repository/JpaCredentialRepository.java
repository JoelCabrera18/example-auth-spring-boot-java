package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.exception.PersonNotFoundException;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.CredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.CredentialOrmEntity;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.PersonOrmEntity;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.mappers.CredentialOrmMapper;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence.SpringCredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence.SpringPersonRepository;

@Repository
public class JpaCredentialRepository extends CredentialRepository {

	private final SpringCredentialRepository springRepository;
	private final SpringPersonRepository springPersonRepository;
	private final CredentialOrmMapper mapper;

	public JpaCredentialRepository(
		SpringCredentialRepository springRepository,
		SpringPersonRepository springPersonRepository,
		CredentialOrmMapper mapper
	) {
		this.springRepository = springRepository;
		this.springPersonRepository = springPersonRepository;
		this.mapper = mapper;
	}

	@Override
	public Optional<Credential> findById(Long credentialId) {
		return springRepository.findById(credentialId).map(mapper::toDomain);
	}

	@Override
	public Optional<Credential> findByCode(Code credentialCode) {
		return springRepository.findByCredentialCode(UUID.fromString(credentialCode.value()))
				.map(mapper::toDomain);
	}

	@Override
	public Optional<Credential> findByEmail(Email email) {
		return springRepository.findByEmail(email.value()).map(mapper::toDomain);
	}

	@Override
	public Credential create(Credential credential) {
		CredentialOrmEntity entity = mapper.toOrm(credential);

		// El dominio solo guarda la referencia por identidad (personId): aquí se
		// resuelve la persona para llenar la columna obligatoria person_id.
		PersonOrmEntity person = springPersonRepository.findById(credential.getPersonId())
			.orElseThrow(() -> new PersonNotFoundException(
				"No existe la persona con id: " + credential.getPersonId()));
		entity.setPerson(person);

		CredentialOrmEntity saved = springRepository.save(entity);
		return mapper.toDomain(saved);
	}
}
