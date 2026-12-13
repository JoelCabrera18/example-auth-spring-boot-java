package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.CredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.mappers.CredentialOrmMapper;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence.SpringCredentialRepository;

@Repository
public class JpaCredentialRepository extends CredentialRepository {

	private final SpringCredentialRepository springRepository;
	private final CredentialOrmMapper mapper;

	public JpaCredentialRepository(SpringCredentialRepository springRepository, CredentialOrmMapper mapper) {
		this.springRepository = springRepository;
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
}
