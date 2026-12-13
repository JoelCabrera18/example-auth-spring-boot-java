package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Credential;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Email;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.PasswordHash;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.CredentialOrmEntity;

/**
 * Mapper entre {@link CredentialOrmEntity} (ORM) y {@link Credential} (dominio).
 */
@Component
public class CredentialOrmMapper {

	public Credential toDomain(CredentialOrmEntity e) {
		return Credential.reconstitute(
			e.getId(),
			new Code(e.getCredentialCode().toString()),
			e.getPerson() != null ? e.getPerson().getId() : null,
			new Email(e.getEmail()),
			e.getPasswordHash() != null ? new PasswordHash(e.getPasswordHash()) : null,
			e.getAuthenticationType(),
			e.isEnabled(),
			e.getLastAuthenticatedAt()
		);
	}

	public CredentialOrmEntity toOrm(Credential domain) {
		return new CredentialOrmEntity(
			domain.getCredentialCode() != null
				? UUID.fromString(domain.getCredentialCode().value())
				: null,
			domain.getEmail().value(),
			domain.getPasswordHash() != null ? domain.getPasswordHash().value() : null,
			domain.getAuthenticationType(),
			domain.isEnabled(),
			domain.getLastAuthenticatedAt(),
			null // person: se establece por el servicio de aplicación antes de persistir
		);
	}
}
