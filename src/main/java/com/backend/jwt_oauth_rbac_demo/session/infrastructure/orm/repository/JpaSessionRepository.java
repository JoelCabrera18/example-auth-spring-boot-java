package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.domain.repository.SessionRepository;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.CredentialOrmEntity;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.SessionOrmEntity;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.mappers.SessionOrmMapper;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence.SpringCredentialRepository;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence.SpringSessionRepository;

@Repository
public class JpaSessionRepository extends SessionRepository {

	private final SpringSessionRepository springRepository;
	private final SpringCredentialRepository springCredentialRepository;
	private final SessionOrmMapper mapper;

	public JpaSessionRepository(
		SpringSessionRepository springRepository,
		SpringCredentialRepository springCredentialRepository,
		SessionOrmMapper mapper
	) {
		this.springRepository = springRepository;
		this.springCredentialRepository = springCredentialRepository;
		this.mapper = mapper;
	}

	@Override
	public Session create(Session session) {
		Long credentialId = session.getCredentialId();
		CredentialOrmEntity credential = springCredentialRepository.findById(credentialId)
			.orElseThrow(() -> new IllegalArgumentException(
				"Credential not found for id: " + credentialId
			));
		SessionOrmEntity entity = mapper.toOrm(session, credential);
		SessionOrmEntity saved = springRepository.save(entity);
		return mapper.toDomain(saved, saved.getCredential());
	}

	@Override
	public Session update(Session session) {
		Long credentialId = session.getCredentialId();
		CredentialOrmEntity credential = springCredentialRepository.findById(credentialId)
			.orElseThrow(() -> new IllegalArgumentException(
				"Credential not found for id: " + credentialId
			));
		SessionOrmEntity entity = mapper.toOrm(session, credential);
		SessionOrmEntity saved = springRepository.save(entity);
		return mapper.toDomain(saved, saved.getCredential());
	}

	@Override
	public Optional<Session> findByCode(Code sessionCode) {
		return springRepository.findBySessionCode(UUID.fromString(sessionCode.value()))
			.map(se -> mapper.toDomain(se, se.getCredential()));
	}

	@Override
	public Optional<Session> findByCodeForUpdate(Code sessionCode) {
		return springRepository.findBySessionCodeForUpdate(UUID.fromString(sessionCode.value()))
			.map(se -> mapper.toDomain(se, se.getCredential()));
	}

	@Override
	public boolean isActive(Code sessionCode, Code accessTokenId, Instant at) {
		return springRepository.findActiveByCode(
			UUID.fromString(sessionCode.value()),
			SessionStatus.ACTIVE,
			at,
			UUID.fromString(accessTokenId.value())
		).isPresent();
	}
}
