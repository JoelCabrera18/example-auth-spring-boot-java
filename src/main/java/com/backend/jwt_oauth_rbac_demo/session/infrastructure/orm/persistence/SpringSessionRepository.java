package com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.persistence;

import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.backend.jwt_oauth_rbac_demo.session.domain.enumeration.SessionStatus;
import com.backend.jwt_oauth_rbac_demo.session.infrastructure.orm.entity.SessionOrmEntity;

@Repository
public interface SpringSessionRepository extends JpaRepository<SessionOrmEntity, Long> {

	Optional<SessionOrmEntity> findBySessionCode(UUID sessionCode);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@EntityGraph(attributePaths = "credential")
	@Query("SELECT s FROM SessionOrmEntity s WHERE s.sessionCode = :sessionCode")
	Optional<SessionOrmEntity> findBySessionCodeForUpdate(
		@Param("sessionCode") UUID sessionCode
	);

	@Query("""
		SELECT s FROM SessionOrmEntity s
		JOIN FETCH s.credential c
		WHERE s.sessionCode = :sessionCode
		  AND s.status = :status
		  AND s.expiresAt > :at
		  AND s.accessTokenId = :accessTokenId
	""")
	Optional<SessionOrmEntity> findActiveByCode(
		@Param("sessionCode") UUID sessionCode,
		@Param("status") SessionStatus status,
		@Param("at") java.time.Instant at,
		@Param("accessTokenId") UUID accessTokenId
	);
}
