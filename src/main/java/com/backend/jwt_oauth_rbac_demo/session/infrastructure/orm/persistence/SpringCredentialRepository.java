package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.CredentialOrmEntity;

@Repository
public interface SpringCredentialRepository extends JpaRepository<CredentialOrmEntity, Long> {

	Optional<CredentialOrmEntity> findByCredentialCode(UUID credentialCode);

	Optional<CredentialOrmEntity> findByEmail(String email);
}
