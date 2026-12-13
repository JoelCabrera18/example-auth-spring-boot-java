package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.backend.jwt_oauth_rbac_demo.session.domain.entity.Session;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.AuthenticationType;
import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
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
			null, // refreshTokenHash: pendiente de esquema ORM
			null, // accessTokenId: pendiente de esquema ORM
			null, // accessTokenIssuedAt: pendiente de esquema ORM
			null, // accessTokenExpiresAt: pendiente de esquema ORM
			sessionEntity.getCreatedAt(),
			sessionEntity.getUpdatedAt(),
			sessionEntity.getExpiresAt(),
			sessionEntity.getRevokedAt()
		);
	}

	public SessionOrmEntity toOrm(Session domain, CredentialOrmEntity credential) {
		Map<String, Object> p = domain.toPrimitives();
		return new SessionOrmEntity(
			p.get("sessionCode") != null
				? UUID.fromString((String) p.get("sessionCode"))
				: null,
			SessionStatus.valueOf((String) p.get("status")),
			Instant.parse((String) p.get("createdAt")),
			Instant.parse((String) p.get("updatedAt")),
			Instant.parse((String) p.get("expiresAt")),
			p.get("revokedAt") != null ? Instant.parse((String) p.get("revokedAt")) : null,
			credential
		);
	}
}
