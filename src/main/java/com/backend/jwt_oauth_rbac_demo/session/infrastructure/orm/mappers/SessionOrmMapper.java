package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.mappers;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.Code;
import com.backend.jwt_oauth_rbac_demo.session.domain.valueobject.RefreshTokenHash;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.CredentialOrmEntity;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.SessionOrmEntity;

/**
 * Mapper entre {@link SessionOrmEntity} (ORM) y {@link Session} (dominio).
 *
 * <p>Los campos {@code personId} y {@code authenticationType} se obtienen de
 * {@link CredentialOrmEntity} mediante JOIN, no se almacenan desnormalizados
 * en la tabla {@code session}.</p>
 */
@Component
public class SessionOrmMapper {

	public Session toDomain(SessionOrmEntity sessionEntity, CredentialOrmEntity credentialEntity) {
		return Session.reconstitute(
			sessionEntity.getId(),
			new Code(sessionEntity.getSessionCode().toString()),
			credentialEntity.getPerson() != null ? credentialEntity.getPerson().getId() : null,
			credentialEntity.getId(),
			credentialEntity.getAuthenticationType(),
			sessionEntity.getStatus(),
			sessionEntity.getRefreshTokenHash() != null
				? RefreshTokenHash.of(sessionEntity.getRefreshTokenHash())
				: null,
			sessionEntity.getAccessTokenId() != null
				? new Code(sessionEntity.getAccessTokenId().toString())
				: null,
			sessionEntity.getAccessTokenIssuedAt(),
			sessionEntity.getAccessTokenExpiresAt(),
			sessionEntity.getCreatedAt(),
			sessionEntity.getUpdatedAt(),
			sessionEntity.getExpiresAt(),
			sessionEntity.getRevokedAt()
		);
	}

	public SessionOrmEntity toOrm(Session domain, CredentialOrmEntity credential) {
		SessionOrmEntity entity = new SessionOrmEntity(
			UUID.fromString(domain.getSessionCode().value()),
			domain.getStatus(),
			domain.getCreatedAt(),
			domain.getUpdatedAt(),
			domain.getExpiresAt(),
			domain.getRevokedAt(),
			credential
		);

		// El id decide si save() hace INSERT (sesión nueva) o UPDATE (sesión
		// existente): sin él, actualizar una sesión intentaría insertarla otra vez.
		entity.setId(domain.getSessionId());
		entity.setRefreshTokenHash(
			domain.getRefreshTokenHash() != null ? domain.getRefreshTokenHash().value() : null
		);
		entity.setAccessTokenId(
			domain.getAccessTokenId() != null ? UUID.fromString(domain.getAccessTokenId().value()) : null
		);
		entity.setAccessTokenIssuedAt(domain.getAccessTokenIssuedAt());
		entity.setAccessTokenExpiresAt(domain.getAccessTokenExpiresAt());

		return entity;
	}
}
